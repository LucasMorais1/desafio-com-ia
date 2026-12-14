package br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.desafio.compradireta.domain.constant.CriterioJulgamento;
import br.com.desafio.compradireta.domain.entity.entities.Proposta;
import br.com.desafio.compradireta.domain.exception.NegocioException;

class ApuracaoVencedorStrategyTest {

    private final MenorPrecoStrategy menorPreco = MenorPrecoStrategy.builder().build();
    private final MaiorDescontoStrategy maiorDesconto = MaiorDescontoStrategy.builder().build();
    private final NaoSeAplicaStrategy naoSeAplica = NaoSeAplicaStrategy.builder().build();

    @Test
    void deveEscolherMenorValorQuandoCriterioMenorPrecoTest() {
        Proposta vencedora = proposta("9.90", "1", 2);
        List<Proposta> propostas = List.of(proposta("10.00", "90", 1), vencedora,
                proposta("11.00", "99", 0));

        Proposta resultado = menorPreco.apurar(propostas);

        assertSame(vencedora, resultado);
        assertEquals(CriterioJulgamento.MENOR_PRECO, menorPreco.getCriterio());
    }

    @Test
    void deveEscolherMaiorPercentualQuandoCriterioMaiorDescontoTest() {
        Proposta vencedora = proposta("999", "15.10", 2);
        List<Proposta> propostas = List.of(proposta("1", "15.00", 1), vencedora,
                proposta("2", "10.00", 0));

        Proposta resultado = maiorDesconto.apurar(propostas);

        assertSame(vencedora, resultado);
        assertEquals(CriterioJulgamento.MAIOR_DESCONTO, maiorDesconto.getCriterio());
    }

    @Test
    void deveEscolherPrimeiroEnvioQuandoPrecoEmpatadoTest() {
        Proposta primeira = proposta("10.0", "1", 0);
        List<Proposta> propostas = List.of(proposta("10.00", "2", 2), primeira);

        Proposta resultado = menorPreco.apurar(propostas);

        assertSame(primeira, resultado);
    }

    @Test
    void deveEscolherPrimeiroEnvioQuandoDescontoEmpatadoTest() {
        Proposta primeira = proposta("10", "15.0", 0);
        List<Proposta> propostas = List.of(proposta("1", "15.00", 2), primeira);

        Proposta resultado = maiorDesconto.apurar(propostas);

        assertSame(primeira, resultado);
    }

    @Test
    void deveRetornarPropostaUnicaQuandoNaoSeAplicaTest() {
        Proposta unica = Proposta.builder().build();

        Proposta resultado = naoSeAplica.apurar(List.of(unica));

        assertSame(unica, resultado);
        assertEquals(CriterioJulgamento.NAO_SE_APLICA, naoSeAplica.getCriterio());
    }

    @Test
    void deveRejeitarQuandoNaoSeAplicaPossuiMultiplasPropostasTest() {
        List<Proposta> propostas = List.of(Proposta.builder().build(), Proposta.builder().build());

        assertThrows(NegocioException.class, () -> naoSeAplica.apurar(propostas));
    }

    @Test
    void deveRejeitarQuandoNaoExistemPropostasTest() {
        assertAll(
                () -> assertThrows(NegocioException.class, () -> menorPreco.apurar(List.of())),
                () -> assertThrows(NegocioException.class, () -> maiorDesconto.apurar(List.of())),
                () -> assertThrows(NegocioException.class, () -> naoSeAplica.apurar(List.of())));
    }

    private Proposta proposta(String valor, String desconto, int hora) {
        return Proposta.builder().valorProposto(new BigDecimal(valor))
                .percentualDesconto(new BigDecimal(desconto))
                .dataEnvio(LocalDateTime.of(2026, 12, 1, hora, 0)).build();
    }
}
