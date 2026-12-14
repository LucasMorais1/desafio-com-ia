package br.com.desafio.compradireta.application;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import br.com.desafio.compradireta.adapter.entrypoint.controller.compradireta.CompraDiretaController;
import br.com.desafio.compradireta.adapter.gateway.dataprovider.compradireta.CompraDiretaJpaRepository;
import br.com.desafio.compradireta.application.config.NotificacaoRabbitProperties;
import br.com.desafio.compradireta.domain.constant.StatusCompraDireta;

/** Requer RabbitMQ real nas propriedades spring.rabbitmq; não usa o banco de desenvolvimento. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:rabbit;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@EnabledIfEnvironmentVariable(named = "RUN_RABBITMQ_TESTS", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RabbitMQIntegrationTest {

    private static final String PREFIXO = "compra-direta.teste." + UUID.randomUUID();

    @Autowired
    private CompraDiretaController controller;
    @Autowired
    private CompraDiretaJpaRepository compras;
    @Autowired
    private RabbitTemplate template;
    @Autowired
    private ConnectionFactory connectionFactory;
    @Autowired
    private NotificacaoRabbitProperties properties;
    @Autowired
    private RabbitListenerEndpointRegistry listeners;

    @DynamicPropertySource
    static void topologiaIsolada(DynamicPropertyRegistry registry) {
        registry.add("compra-direta.notificacao.exchange", () -> PREFIXO + ".exchange");
        registry.add("compra-direta.notificacao.fila", () -> PREFIXO + ".fila");
        registry.add("compra-direta.notificacao.dead-letter-exchange", () -> PREFIXO + ".dlx");
        registry.add("compra-direta.notificacao.dead-letter-fila", () -> PREFIXO + ".dlq");
    }

    @AfterAll
    void removerTopologiaDeTeste() {
        listeners.stop();
        RabbitAdmin admin = new RabbitAdmin(connectionFactory);
        admin.deleteQueue(properties.getFila());
        admin.deleteQueue(properties.getDeadLetterFila());
        admin.deleteExchange(properties.getExchange());
        admin.deleteExchange(properties.getDeadLetterExchange());
    }

    @Test
    void deveNotificarSemDuplicarQuandoPublicacaoPassaPeloBrokerTest() {
        Long id = compras.findAll().stream().filter(c -> c.getNumero().equals("CD-0001/2026"))
                .findFirst().orElseThrow().getId();

        controller.publicar(id);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertEquals(3, controller.listarNotificacoes(id).getBody().size()));
        assertEquals(StatusCompraDireta.PUBLICADA, compras.findById(id).orElseThrow().getStatus());
        template.convertAndSend(properties.getExchange(), properties.getRoutingKey(), id);
        // Uma mensagem inválida, enviada depois da repetida, permite aguardar o processamento da fila.
        template.convertAndSend(properties.getExchange(), properties.getRoutingKey(), -1L);
        assertNotNull(template.receive(properties.getDeadLetterFila(), 10000));
        assertEquals(3, controller.listarNotificacoes(id).getBody().size());
    }

    @Test
    void deveEncaminharParaDlqQuandoTentativasEsgotadasTest() {
        template.convertAndSend(properties.getExchange(), properties.getRoutingKey(), -2L);

        var mensagem = template.receiveAndConvert(properties.getDeadLetterFila(), 10000);

        assertEquals(-2L, mensagem);
    }
}
