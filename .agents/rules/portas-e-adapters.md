# Portas e adapters
Escopo: domain/interfaces/** e adapter/gateway/**.
- Portas DEVEM ser interfaces com prefixo I no domínio; persistência em dataprovider e integrações em integration.
- Implementações DEVEM ficar em adapter/gateway, com sufixo Impl; repositórios DEVEM terminar em JpaRepository.
- Use cases NÃO DEVEM acessar repositórios Spring Data ou RabbitTemplate diretamente.
- Beans de adapters DEVEM ser criados nas factories da aplicação.
- Exemplo real: domain/interfaces/dataprovider/INotificacaoFornecedorDataProvider.java e adapter/gateway/dataprovider/notificacao/NotificacaoFornecedorDataProviderImpl.java.
