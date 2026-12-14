package br.com.desafio.compradireta.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "compra-direta.notificacao")
public class NotificacaoRabbitProperties {

    private String exchange;
    private String fila;
    private String routingKey;
    private String deadLetterExchange;
    private String deadLetterFila;
    private String deadLetterRoutingKey;
}
