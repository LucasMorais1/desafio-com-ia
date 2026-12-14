# Testes
Escopo: backend/src/test/**.
- Use JUnit 5, Mockito e AAA (preparação, ação, verificação).
- Métodos DEVEM seguir deve[Comportamento]Quando[Cenario]Test.
- Portas externas DEVEM ser mockadas; entidades, converters, validação e estratégias DEVEM ser reais no domínio.
- Cubra sucesso, rejeição sem efeitos, cada critério, exclusividade, desempate por envio mais antigo (decisão do usuário) e mensagens repetidas.
- Testes de infraestrutura DEVEM verificar contratos que mocks não demonstram, como unicidade/transação.
- Exemplo real sob src/test/java/br/com/desafio/compradireta: domain/usecase/proposta/registrar/RegistrarPropostaUseCaseTest.java.
- Execute mvn -f backend/pom.xml test; NÃO declare integração RabbitMQ validada sem broker acessível.
