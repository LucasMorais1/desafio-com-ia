# Mensageria
Escopo: publicação/notificações, adapters AMQP, application/config e application.yml.
- Comunicação publicação/processamento DEVE passar pelo RabbitMQ; NÃO chame o processador diretamente no publicador.
- Topologia DEVE ter exchange direta durável, fila durável, binding e DLX/DLQ. Nomes DEVEM vir de propriedades.
- Produtor DEVE implementar porta e enviar somente ID da compra, sem entidades JPA.
- Consumidor DEVE delegar a um use case; confirmação DEVE ocorrer após persistência transacional. Erros DEVEM ter tentativas limitadas e terminar na DLQ.
- Reprocessar NÃO DEVE duplicar notificações: consulta prévia e unicidade compra/fornecedor no banco. Falha DEVE reverter a tentativa antes de repetir.
- Reprocessamento da DLQ DEVE ocorrer após corrigir a causa, republicando para exchange/routing key original pelo painel RabbitMQ; NÃO crie endpoint extra.
- Exemplo real de porta reutilizável: domain/interfaces/dataprovider/INotificacaoFornecedorDataProvider.java; montagem: application/factory/dataprovider/DataProviderFactory.java.
