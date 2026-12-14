package br.com.desafio.compradireta.application.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

class RabbitMQConfigTest {

    @Test
    void deveDeclararTopologiaDuravelQuandoConfiguradaTest() {
        var properties = new NotificacaoRabbitProperties();
        properties.setExchange("publicacao");
        properties.setFila("notificacao");
        properties.setRoutingKey("publicada");
        properties.setDeadLetterExchange("dlx");
        properties.setDeadLetterFila("dlq");
        properties.setDeadLetterRoutingKey("erro");

        var topologia = new RabbitMQConfig().notificacaoTopologia(properties);

        var filas = topologia.getDeclarablesByType(Queue.class);
        assertEquals(2, filas.size());
        assertTrue(filas.stream().allMatch(Queue::isDurable));
        Queue principal = filas.stream().filter(q -> q.getName().equals("notificacao")).findFirst().orElseThrow();
        assertEquals("dlx", principal.getArguments().get("x-dead-letter-exchange"));
        assertEquals("erro", principal.getArguments().get("x-dead-letter-routing-key"));
        assertTrue(topologia.getDeclarablesByType(DirectExchange.class).stream()
                .allMatch(DirectExchange::isDurable));
        assertEquals(2, topologia.getDeclarablesByType(Binding.class).size());
        assertTrue(topologia.getDeclarablesByType(Binding.class).stream().anyMatch(
                b -> b.getExchange().equals("publicacao") && b.getDestination().equals("notificacao")
                        && b.getRoutingKey().equals("publicada")));
        assertTrue(topologia.getDeclarablesByType(Binding.class).stream().anyMatch(
                b -> b.getExchange().equals("dlx") && b.getDestination().equals("dlq")
                        && b.getRoutingKey().equals("erro")));
    }

    @Test
    void deveUsarCanalTransacionalQuandoTemplateCriadoTest() {
        var template = new RabbitMQConfig().rabbitTemplate(mock(ConnectionFactory.class));

        assertTrue(template.isChannelTransacted());
    }
}
