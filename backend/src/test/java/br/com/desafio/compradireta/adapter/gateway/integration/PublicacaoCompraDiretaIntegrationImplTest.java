package br.com.desafio.compradireta.adapter.gateway.integration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class PublicacaoCompraDiretaIntegrationImplTest {

    @Test
    void deveEnviarIdQuandoPublicacaoSolicitadaTest() {
        RabbitTemplate template = mock(RabbitTemplate.class);
        var integration = new PublicacaoCompraDiretaIntegrationImpl(template, "exchange", "routing-key");

        integration.publicar(10L);

        verify(template).convertAndSend("exchange", "routing-key", 10L);
    }

    @Test
    void devePropagarErroQuandoBrokerIndisponivelTest() {
        RabbitTemplate template = mock(RabbitTemplate.class);
        var integration = new PublicacaoCompraDiretaIntegrationImpl(template, "exchange", "routing-key");
        doThrow(new AmqpException("Indisponível")).when(template)
                .convertAndSend("exchange", "routing-key", 10L);

        assertThrows(AmqpException.class, () -> integration.publicar(10L));
    }
}
