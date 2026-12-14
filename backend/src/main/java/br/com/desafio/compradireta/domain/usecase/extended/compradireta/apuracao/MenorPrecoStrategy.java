package br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao;

import java.util.Comparator;
import java.util.List;

import br.com.desafio.compradireta.domain.constant.CriterioJulgamento;
import br.com.desafio.compradireta.domain.entity.entities.Proposta;
import br.com.desafio.compradireta.domain.validation.Validator;
import lombok.Builder;

@Builder
public class MenorPrecoStrategy implements IApuracaoVencedorStrategy {

    @Override
    public CriterioJulgamento getCriterio() {
        return CriterioJulgamento.MENOR_PRECO;
    }

    @Override
    public Proposta apurar(List<Proposta> propostas) {
        Validator.isTrue(!propostas.isEmpty(), "Não é possível apurar sem propostas");
        return propostas.stream()
                .min(Comparator.comparing(Proposta::getValorProposto)
                        .thenComparing(Proposta::getDataEnvio))
                .orElseThrow();
    }
}
