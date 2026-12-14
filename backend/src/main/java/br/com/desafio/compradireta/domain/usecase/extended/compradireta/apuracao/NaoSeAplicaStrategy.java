package br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao;

import java.util.List;

import br.com.desafio.compradireta.domain.constant.CriterioJulgamento;
import br.com.desafio.compradireta.domain.entity.entities.Proposta;
import br.com.desafio.compradireta.domain.validation.Validator;
import lombok.Builder;

@Builder
public class NaoSeAplicaStrategy implements IApuracaoVencedorStrategy {

    @Override
    public CriterioJulgamento getCriterio() {
        return CriterioJulgamento.NAO_SE_APLICA;
    }

    @Override
    public Proposta apurar(List<Proposta> propostas) {
        Validator.isTrue(propostas.size() == 1,
                "A inexigibilidade deve possuir exatamente uma proposta");
        return propostas.get(0);
    }
}
