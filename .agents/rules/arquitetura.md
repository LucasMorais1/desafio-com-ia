# Arquitetura
Escopo: backend/src/main/java/br/com/desafio/compradireta/**.
- domain DEVE conter regras, entidades, portas e use cases; NÃO DEVE importar adapter, application, Spring ou AMQP.
- adapter/entrypoint DEVE receber REST/mensagens; adapter/gateway DEVE implementar portas externas.
- application/config DEVE configurar infraestrutura; application/factory DEVE montar beans.
- Entidades existentes usam Jakarta Persistence e Lombok; NÃO altere esse padrão.
- Exemplo real: domain/usecase/compradireta/criar/CriarCompraDiretaUseCase.java e application/factory/usecase/CompraDiretaUseCaseFactory.java.
- Contraexemplo: importar RabbitTemplate no use case inverte a dependência.
