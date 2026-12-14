package br.com.desafio.compradireta.domain.usecase.compradireta.apurar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.desafio.compradireta.domain.constant.*;
import br.com.desafio.compradireta.domain.entity.entities.*;
import br.com.desafio.compradireta.domain.exception.*;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.*;
import br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao.*;

@ExtendWith(MockitoExtension.class)
class ApurarVencedorCompraDiretaUseCaseTest {

    @Mock
    private ICompraDiretaDataProvider compras;
    @Mock
    private IPropostaDataProvider propostas;
    private ApurarVencedorCompraDiretaUseCase useCase;

    @BeforeEach
    void setUp() {
        Map<CriterioJulgamento, IApuracaoVencedorStrategy> estrategias = List.<IApuracaoVencedorStrategy>of(
                MenorPrecoStrategy.builder().build(), MaiorDescontoStrategy.builder().build(),
                NaoSeAplicaStrategy.builder().build()).stream()
                .collect(Collectors.toMap(IApuracaoVencedorStrategy::getCriterio, Function.identity()));
        useCase = ApurarVencedorCompraDiretaUseCase.builder().compraDiretaDataProvider(compras)
                .propostaDataProvider(propostas).estrategias(estrategias).build();
    }

    @ParameterizedTest
    @EnumSource(CriterioJulgamento.class)
    void deveHomologarQuandoPropostasValidasTest(CriterioJulgamento criterio) {
        CompraDireta compra = compra(criterio, StatusCompraDireta.PUBLICADA);
        Fornecedor fornecedor = Fornecedor.builder().id(2L).build();
        Proposta proposta = Proposta.builder().fornecedor(fornecedor).valorProposto(BigDecimal.TEN)
                .percentualDesconto(BigDecimal.TEN).dataEnvio(LocalDateTime.now()).build();
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra));
        when(propostas.listarPorCompraDireta(10L)).thenReturn(List.of(proposta));
        when(compras.salvar(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = useCase.executar(10L);

        assertEquals(StatusCompraDireta.HOMOLOGADA, resultado.getStatus());
        assertSame(fornecedor, compra.getFornecedorVencedor());
        assertNotNull(compra.getDataHomologacao());
        verify(compras).salvar(compra);
    }

    @Test
    void deveHomologarQuandoCompraEmJulgamentoTest() {
        CompraDireta compra = compra(CriterioJulgamento.NAO_SE_APLICA, StatusCompraDireta.EM_JULGAMENTO);
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra));
        when(propostas.listarPorCompraDireta(10L)).thenReturn(List.of(Proposta.builder()
                .fornecedor(Fornecedor.builder().id(1L).build()).build()));
        when(compras.salvar(any())).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.executar(10L);

        assertEquals(StatusCompraDireta.HOMOLOGADA, compra.getStatus());
    }

    @ParameterizedTest
    @EnumSource(value = StatusCompraDireta.class, names = {"RASCUNHO", "CANCELADA", "HOMOLOGADA"})
    void deveRejeitarQuandoStatusNaoPermiteApuracaoTest(StatusCompraDireta status) {
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra(CriterioJulgamento.MENOR_PRECO, status)));

        assertThrows(NegocioException.class, () -> useCase.executar(10L));

        verify(compras, never()).salvar(any());
        verifyNoInteractions(propostas);
    }

    @Test
    void deveRejeitarQuandoCompraNaoExisteTest() {
        when(compras.buscarPorId(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> useCase.executar(10L));

        verify(compras, never()).salvar(any());
        verifyNoInteractions(propostas);
    }

    @Test
    void deveRejeitarQuandoNaoExistemPropostasTest() {
        CompraDireta compra = compra(CriterioJulgamento.MENOR_PRECO, StatusCompraDireta.PUBLICADA);
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra));
        when(propostas.listarPorCompraDireta(10L)).thenReturn(List.of());

        assertThrows(NegocioException.class, () -> useCase.executar(10L));

        assertEquals(StatusCompraDireta.PUBLICADA, compra.getStatus());
        verify(compras, never()).salvar(any());
    }

    @Test
    void deveManterCompraQuandoExclusividadeInvalidaTest() {
        CompraDireta compra = compra(CriterioJulgamento.NAO_SE_APLICA, StatusCompraDireta.PUBLICADA);
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra));
        when(propostas.listarPorCompraDireta(10L)).thenReturn(List.of(
                Proposta.builder().build(), Proposta.builder().build()));

        assertThrows(NegocioException.class, () -> useCase.executar(10L));

        assertNull(compra.getFornecedorVencedor());
        assertNull(compra.getDataHomologacao());
        assertEquals(StatusCompraDireta.PUBLICADA, compra.getStatus());
        verify(compras, never()).salvar(any());
    }

    @Test
    void deveRejeitarQuandoEstrategiaNaoRegistradaTest() {
        var semEstrategias = ApurarVencedorCompraDiretaUseCase.builder().compraDiretaDataProvider(compras)
                .propostaDataProvider(propostas).estrategias(Map.of()).build();
        when(compras.buscarPorId(10L)).thenReturn(Optional.of(compra(
                CriterioJulgamento.MENOR_PRECO, StatusCompraDireta.PUBLICADA)));
        when(propostas.listarPorCompraDireta(10L)).thenReturn(List.of(Proposta.builder().build()));

        assertThrows(NegocioException.class, () -> semEstrategias.executar(10L));

        verify(compras, never()).salvar(any());
    }

    private CompraDireta compra(CriterioJulgamento criterio, StatusCompraDireta status) {
        return CompraDireta.builder().id(10L).criterioJulgamento(criterio).status(status).build();
    }
}
