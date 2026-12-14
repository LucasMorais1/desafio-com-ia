package br.com.desafio.compradireta.domain.usecase.notificacao.processar;

import java.time.LocalDateTime;

import br.com.desafio.compradireta.domain.constant.StatusNotificacao;
import br.com.desafio.compradireta.domain.entity.entities.CompraDireta;
import br.com.desafio.compradireta.domain.entity.entities.NotificacaoFornecedor;
import br.com.desafio.compradireta.domain.exception.RecursoNaoEncontradoException;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.ICompraDiretaDataProvider;
import br.com.desafio.compradireta.domain.interfaces.dataprovider.INotificacaoFornecedorDataProvider;
import lombok.Builder;

@Builder
public class ProcessarNotificacoesCompraDiretaUseCase {

    private final ICompraDiretaDataProvider compraDiretaDataProvider;
    private final INotificacaoFornecedorDataProvider notificacaoFornecedorDataProvider;

    public void executar(Long compraDiretaId) {
        CompraDireta compra = compraDiretaDataProvider.buscarPorId(compraDiretaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Compra direta não encontrada"));

        compra.getFornecedoresConvidados().forEach(convite -> {
            if (!notificacaoFornecedorDataProvider.existePorCompraDiretaEFornecedor(
                    compraDiretaId, convite.getFornecedor().getId())) {
                notificacaoFornecedorDataProvider.salvar(NotificacaoFornecedor.builder()
                        .compraDireta(compra)
                        .fornecedor(convite.getFornecedor())
                        .dataEnvio(LocalDateTime.now())
                        .status(StatusNotificacao.ENVIADA)
                        .build());
            }
        });
    }
}
