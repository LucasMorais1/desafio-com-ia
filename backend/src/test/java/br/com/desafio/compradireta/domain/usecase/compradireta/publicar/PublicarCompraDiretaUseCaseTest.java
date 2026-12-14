package br.com.desafio.compradireta.domain.usecase.compradireta.publicar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import br.com.desafio.compradireta.domain.constant.StatusCompraDireta;
import br.com.desafio.compradireta.domain.entity.entities.CompraDireta;
import br.com.desafio.compradireta.domain.entity.entities.CompraDiretaFornecedor;
import br.com.desafio.compradireta.domain.entity.entities.Fornecedor;
import br.com.desafio.compradireta.domain.exception.NegocioException;
import br.com.desafio.compradireta.domain.exception.RecursoNaoEncontradoException;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.ICompraDiretaDataProvider;
import br.com.desafio.compradireta.domain.interfaces.integration.IPublicacaoCompraDiretaIntegration;
import br.com.desafio.compradireta.domain.usecase.compradireta.dto.CompraDiretaResumoOutput;

@ExtendWith(MockitoExtension.class)
class PublicarCompraDiretaUseCaseTest {

    @Mock
    private ICompraDiretaDataProvider compraDiretaDataProvider;

    @Mock
    private IPublicacaoCompraDiretaIntegration publicacaoCompraDiretaIntegration;

    private PublicarCompraDiretaUseCase publicarCompraDiretaUseCase;

    @BeforeEach
    void setUp() {
        publicarCompraDiretaUseCase = PublicarCompraDiretaUseCase.builder()
                .compraDiretaDataProvider(compraDiretaDataProvider)
                .publicacaoCompraDiretaIntegration(publicacaoCompraDiretaIntegration)
                .build();
    }

    @Test
    void devePublicarCompraDiretaQuandoCompraEmRascunhoTest() {
        Fornecedor fornecedor = Fornecedor.builder().id(1L).razaoSocial("Alpha").email("alpha@teste.com").build();
        CompraDireta compraDireta = compraDiretaEmRascunho(fornecedor);
        when(compraDiretaDataProvider.buscarPorId(10L)).thenReturn(Optional.of(compraDireta));
        when(compraDiretaDataProvider.salvar(any(CompraDireta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CompraDiretaResumoOutput output = publicarCompraDiretaUseCase.executar(10L);

        assertEquals(StatusCompraDireta.PUBLICADA, output.getStatus());
        verify(publicacaoCompraDiretaIntegration).publicar(10L);
    }

    @Test
    void deveLancarNegocioExceptionQuandoCompraNaoEstaEmRascunhoTest() {
        CompraDireta compraDireta = compraDiretaEmRascunho(Fornecedor.builder().id(1L).build());
        compraDireta.setStatus(StatusCompraDireta.PUBLICADA);
        when(compraDiretaDataProvider.buscarPorId(10L)).thenReturn(Optional.of(compraDireta));

        assertThrows(NegocioException.class, () -> publicarCompraDiretaUseCase.executar(10L));
        verifyNoInteractions(publicacaoCompraDiretaIntegration);
    }

    @Test
    void deveLancarRecursoNaoEncontradoExceptionQuandoCompraNaoExisteTest() {
        when(compraDiretaDataProvider.buscarPorId(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> publicarCompraDiretaUseCase.executar(10L));
        verifyNoInteractions(publicacaoCompraDiretaIntegration);
    }

    @Test
    void devePropagarFalhaQuandoIntegracaoIndisponivelTest() {
        CompraDireta compra = compraDiretaEmRascunho(Fornecedor.builder().id(1L).build());
        when(compraDiretaDataProvider.buscarPorId(10L)).thenReturn(Optional.of(compra));
        when(compraDiretaDataProvider.salvar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new IllegalStateException("RabbitMQ indisponível"))
                .when(publicacaoCompraDiretaIntegration).publicar(10L);

        assertThrows(IllegalStateException.class, () -> publicarCompraDiretaUseCase.executar(10L));
    }

    private CompraDireta compraDiretaEmRascunho(Fornecedor fornecedor) {
        CompraDireta compraDireta = CompraDireta.builder()
                .id(10L)
                .numero("CD-0001/2026")
                .status(StatusCompraDireta.RASCUNHO)
                .build();
        compraDireta.setFornecedoresConvidados(List.of(CompraDiretaFornecedor.builder()
                .compraDireta(compraDireta)
                .fornecedor(fornecedor)
                .build()));
        return compraDireta;
    }
}
