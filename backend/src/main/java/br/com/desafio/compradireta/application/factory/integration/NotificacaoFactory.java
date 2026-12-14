package br.com.desafio.compradireta.application.factory.integration;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.desafio.compradireta.adapter.entrypoint.messaging.NotificacaoCompraDiretaConsumer;
import br.com.desafio.compradireta.adapter.gateway.integration.PublicacaoCompraDiretaIntegrationImpl;
import br.com.desafio.compradireta.application.config.NotificacaoRabbitProperties;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.ICompraDiretaDataProvider;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.INotificacaoFornecedorDataProvider;
import br.com.desafio.compradireta.domain.interfaces.integration.IPublicacaoCompraDiretaIntegration;
import br.com.desafio.compradireta.domain.usecase.notificacao.processar.ProcessarNotificacoesCompraDiretaUseCase;

@Configuration
public class NotificacaoFactory {

    @Bean
    public IPublicacaoCompraDiretaIntegration publicacaoCompraDiretaIntegration(
            RabbitTemplate rabbitTemplate, NotificacaoRabbitProperties properties) {
        return new PublicacaoCompraDiretaIntegrationImpl(
                rabbitTemplate, properties.getExchange(), properties.getRoutingKey());
    }

    @Bean
    public ProcessarNotificacoesCompraDiretaUseCase processarNotificacoesCompraDiretaUseCase(
            ICompraDiretaDataProvider compraDiretaDataProvider,
            INotificacaoFornecedorDataProvider notificacaoFornecedorDataProvider) {
        return ProcessarNotificacoesCompraDiretaUseCase.builder()
                .compraDiretaDataProvider(compraDiretaDataProvider)
                .notificacaoFornecedorDataProvider(notificacaoFornecedorDataProvider)
                .build();
    }

    @Bean
    public NotificacaoCompraDiretaConsumer notificacaoCompraDiretaConsumer(
            ProcessarNotificacoesCompraDiretaUseCase processarNotificacoesCompraDiretaUseCase) {
        return new NotificacaoCompraDiretaConsumer(processarNotificacoesCompraDiretaUseCase);
    }
}
