package br.com.desafio.compradireta.application.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(NotificacaoRabbitProperties.class)
public class RabbitMQConfig {

    @Bean
    public Declarables notificacaoTopologia(NotificacaoRabbitProperties properties) {
        DirectExchange exchange = new DirectExchange(properties.getExchange());
        DirectExchange dlx = new DirectExchange(properties.getDeadLetterExchange());
        Queue fila = QueueBuilder.durable(properties.getFila())
                .deadLetterExchange(properties.getDeadLetterExchange())
                .deadLetterRoutingKey(properties.getDeadLetterRoutingKey())
                .build();
        Queue dlq = QueueBuilder.durable(properties.getDeadLetterFila()).build();
        return new Declarables(exchange, dlx, fila, dlq,
                BindingBuilder.bind(fila).to(exchange).with(properties.getRoutingKey()),
                BindingBuilder.bind(dlq).to(dlx).with(properties.getDeadLetterRoutingKey()));
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        // Sincroniza o envio com a transação JPA iniciada pelo endpoint de publicação.
        template.setChannelTransacted(true);
        return template;
    }
}
