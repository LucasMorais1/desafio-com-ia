package br.com.desafio.compradireta.adapter.entrypoint.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;

import br.com.desafio.compradireta.domain.usecase.notificacao.processar.ProcessarNotificacoesCompraDiretaUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class NotificacaoCompraDiretaConsumer {

    private final ProcessarNotificacoesCompraDiretaUseCase processarNotificacoesCompraDiretaUseCase;

    @Transactional
    @RabbitListener(queues = "${compra-direta.notificacao.fila}")
    public void receber(Long compraDiretaId) {
        processarNotificacoesCompraDiretaUseCase.executar(compraDiretaId);
    }
}
