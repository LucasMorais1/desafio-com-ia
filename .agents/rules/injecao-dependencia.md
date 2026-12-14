# Injeção de dependência
Escopo: application/factory/**, domain/usecase/** e adapters novos.
- Use cases e estratégias NÃO DEVEM ter @Component, @Service ou @Autowired.
- Use cases e estratégias novos DEVEM ter @Bean em @Configuration de application/factory, via builder quando oferecido.
- Integrações e consumidores novos DEVEM ser montados explicitamente por factory; anotações de infraestrutura nos adapters são permitidas.
- Estratégias DEVEM ser injetadas pela interface; novo critério NÃO DEVE exigir alterar o use case.
- Exemplo real: application/factory/usecase/CompraDiretaUseCaseFactory.java e application/factory/extended/ExtendedUseCaseFactory.java.
