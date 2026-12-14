package br.com.desafio.compradireta.domain.usecase.notificacao.processar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.desafio.compradireta.domain.constant.StatusNotificacao;
import br.com.desafio.compradireta.domain.entity.entities.*;
import br.com.desafio.compradireta.domain.exception.RecursoNaoEncontradoException;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.*;

@ExtendWith(MockitoExtension.class)
class ProcessarNotificacoesCompraDiretaUseCaseTest {

    @Mock
    private ICompraDiretaDataProvider compras;
    @Mock
    private INotificacaoFornecedorDataProvider notificacoes;
    private ProcessarNotificacoesCompraDiretaUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = ProcessarNotificacoesCompraDiretaUseCase.builder()
                .compraDiretaDataProvider(compras).notificacaoFornecedorDataProvider(notificacoes).build();
    }

    @Test
    void deveNotificarTodosQuandoCompraPossuiConvidadosTest() {
        CompraDireta compra = compra();
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra));

        useCase.executar(10L);

        ArgumentCaptor<NotificacaoFornecedor> captor = ArgumentCaptor.forClass(NotificacaoFornecedor.class);
        verify(notificacoes, times(3)).salvar(captor.capture());
        assertEquals(List.of(1L, 2L, 3L), captor.getAllValues().stream()
                .map(n -> n.getFornecedor().getId()).toList());
        captor.getAllValues().forEach(n -> {
            assertSame(compra, n.getCompraDireta());
            assertEquals(StatusNotificacao.ENVIADA, n.getStatus());
            assertNotNull(n.getDataEnvio());
        });
    }

    @Test
    void deveIgnorarNotificacoesQuandoMensagemReprocessadaTest() {
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra()));
        when(notificacoes.existePorCompraDiretaEFornecedor(eq(10L), anyLong())).thenReturn(true);

        useCase.executar(10L);

        verify(notificacoes, never()).salvar(any());
    }

    @Test
    void deveSalvarSomenteFaltantesQuandoParteJaNotificadaTest() {
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra()));
        when(notificacoes.existePorCompraDiretaEFornecedor(10L, 1L)).thenReturn(true);

        useCase.executar(10L);

        verify(notificacoes, times(2)).salvar(any());
    }

    @Test
    void deveRejeitarQuandoCompraNaoExisteTest() {
        when(compras.buscarPorId(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> useCase.executar(10L));

        verifyNoInteractions(notificacoes);
    }

    @Test
    void devePropagarFalhaQuandoPersistenciaFalhaTest() {
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra()));
        when(notificacoes.salvar(any())).thenThrow(new IllegalStateException("Falha no banco"));

        assertThrows(IllegalStateException.class, () -> useCase.executar(10L));
    }

    private CompraDireta compra() {
        CompraDireta compra = CompraDireta.builder().id(10L).build();
        compra.setFornecedoresConvidados(List.of(1L, 2L, 3L).stream()
                .map(id -> CompraDiretaFornecedor.builder().compraDireta(compra)
                        .fornecedor(Fornecedor.builder().id(id).build()).build()).toList());
        return compra;
    }
}
