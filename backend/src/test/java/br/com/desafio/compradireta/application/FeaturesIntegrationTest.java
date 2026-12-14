package br.com.desafio.compradireta.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.desafio.compradireta.adapter.entrypoint.controller.compradireta.CompraDiretaController;
import br.com.desafio.compradireta.adapter.entrypoint.messaging.NotificacaoCompraDiretaConsumer;
import br.com.desafio.compradireta.adapter.gateway.dataprovider.compradireta.CompraDiretaJpaRepository;
import br.com.desafio.compradireta.adapter.gateway.dataprovider.notificacao.NotificacaoFornecedorJpaRepository;
import br.com.desafio.compradireta.domain.constant.*;
import br.com.desafio.compradireta.domain.entity.entities.*;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.INotificacaoFornecedorDataProvider;
import br.com.desafio.compradireta.domain.interfaces.integration.IPublicacaoCompraDiretaIntegration;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:features;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.format_sql=false",
        "spring.rabbitmq.dynamic=false",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class FeaturesIntegrationTest {

    @Autowired
    private CompraDiretaController controller;
    @Autowired
    private NotificacaoCompraDiretaConsumer consumer;
    @Autowired
    private CompraDiretaJpaRepository compras;
    @Autowired
    private NotificacaoFornecedorJpaRepository notificacoes;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @MockBean
    private IPublicacaoCompraDiretaIntegration publicacao;
    @SpyBean
    private INotificacaoFornecedorDataProvider notificacaoDataProvider;

    @AfterEach
    void limparNotificacoes() {
        notificacoes.deleteAll();
    }

    @Test
    void deveCriarSomenteUmaNotificacaoPorFornecedorQuandoMensagemRepetidaTest() {
        Long id = compra("CD-0001/2026").getId();

        consumer.receber(id);
        consumer.receber(id);

        assertEquals(3, controller.listarNotificacoes(id).getBody().size());
        assertTrue(notificacoes.findByCompraDiretaId(id).stream()
                .allMatch(n -> n.getStatus() == StatusNotificacao.ENVIADA));
    }

    @Test
    void deveReverterTentativaQuandoSegundoFornecedorFalhaTest() {
        Long id = compra("CD-0001/2026").getId();
        doCallRealMethod().doThrow(new IllegalStateException("Falha simulada"))
                .doCallRealMethod().when(notificacaoDataProvider).salvar(any());

        assertThrows(IllegalStateException.class, () -> consumer.receber(id));

        assertEquals(0, notificacoes.count());
        consumer.receber(id);
        assertEquals(3, notificacoes.findByCompraDiretaId(id).size());
    }

    @Test
    void deveImpedirDuplicidadeNoBancoQuandoConsultaPreviaNaoEvitaCorridaTest() {
        CompraDireta compra = compra("CD-0001/2026");
        consumer.receber(compra.getId());

        assertThrows(DataIntegrityViolationException.class, () -> notificacoes.saveAndFlush(
                NotificacaoFornecedor.builder().compraDireta(compra)
                        .fornecedor(compra.getFornecedoresConvidados().get(0).getFornecedor())
                        .dataEnvio(LocalDateTime.now()).status(StatusNotificacao.ENVIADA).build()));

        assertEquals(3, notificacoes.count());
    }

    @Test
    void deveReverterPublicacaoQuandoEnvioFalhaTest() {
        Long id = compra("CD-0001/2026").getId();
        doThrow(new IllegalStateException("RabbitMQ indisponível")).when(publicacao).publicar(id);

        assertThrows(IllegalStateException.class, () -> controller.publicar(id));

        assertEquals(StatusCompraDireta.RASCUNHO, compras.findById(id).orElseThrow().getStatus());
        assertEquals(0, notificacoes.count());
    }

    @Test
    void deveHomologarTresCenariosQuandoMassaDeDemonstracaoCarregadaTest() {
        // Reverte a demonstração ao fim do teste para preservar a massa do contexto.
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            for (String numero : new String[] {"DEMO-MENOR-PRECO", "DEMO-MAIOR-DESCONTO", "DEMO-INEXIGIBILIDADE"}) {
                CompraDireta compra = compra(numero);
                controller.apurarVencedor(compra.getId());
                var detalhe = controller.buscar(compra.getId()).getBody();
                assertEquals(StatusCompraDireta.HOMOLOGADA, detalhe.getStatus());
                assertEquals(numero.equals("DEMO-INEXIGIBILIDADE") ? 4L : 2L,
                        compras.findById(compra.getId()).orElseThrow().getFornecedorVencedor().getId());
            }
            status.setRollbackOnly();
        });
    }

    private CompraDireta compra(String numero) {
        return compras.findAll().stream().filter(c -> numero.equals(c.getNumero())).findFirst().orElseThrow();
    }
}
