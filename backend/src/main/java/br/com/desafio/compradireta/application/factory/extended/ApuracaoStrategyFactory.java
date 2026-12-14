package br.com.desafio.compradireta.application.factory.extended;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao.IApuracaoVencedorStrategy;
import br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao.MaiorDescontoStrategy;
import br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao.MenorPrecoStrategy;
import br.com.desafio.compradireta.domain.usecase.extended.compradireta.apuracao.NaoSeAplicaStrategy;

@Configuration
public class ApuracaoStrategyFactory {

    @Bean
    public IApuracaoVencedorStrategy menorPrecoStrategy() {
        return MenorPrecoStrategy.builder().build();
    }

    @Bean
    public IApuracaoVencedorStrategy maiorDescontoStrategy() {
        return MaiorDescontoStrategy.builder().build();
    }

    @Bean
    public IApuracaoVencedorStrategy naoSeAplicaStrategy() {
        return NaoSeAplicaStrategy.builder().build();
    }
}
