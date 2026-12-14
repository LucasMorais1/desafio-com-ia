package br.com.desafio.compradireta.adapter.gateway.integration;

import org.springframework.amqp.rabbit.core.RabbitTemplate;

import br.com.desafio.compradireta.domain.interfaces.integration.IPublicacaoCompraDiretaIntegration;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PublicacaoCompraDiretaIntegrationImpl implements IPublicacaoCompraDiretaIntegration {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    @Override
    public void publicar(Long compraDiretaId) {
        rabbitTemplate.convertAndSend(exchange, routingKey, compraDiretaId);
    }
}
