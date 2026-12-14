# Compra Direta

Sistema de compras públicas: INEXIGIBILIDADE aceita NAO_SE_APLICA e exatamente um convidado; DISPENSA_DE_LICITACAO aceita MENOR_PRECO ou MAIOR_DESCONTO e pelo menos três convidados. Fluxo: RASCUNHO → PUBLICADA → HOMOLOGADA; CANCELADA antes da homologação. O código também aceita EM_JULGAMENTO para propostas e apuração.

Stack: Java 17, Spring Boot 3.2.5, PostgreSQL 16, RabbitMQ 3.13, Liquibase, Lombok, Vue 2.6.14 e Vuetify 2.6.15. As dependências necessárias às features já estão no pom.

## Comandos a partir da raiz

```sh
docker compose up -d
mvn -f backend/pom.xml spring-boot:run
mvn -f backend/pom.xml test
mvn -f backend/pom.xml -Dtest=PublicarCompraDiretaUseCaseTest test
npm --prefix frontend install
npm --prefix frontend run serve
npm --prefix frontend run build
```

No PowerShell use mvn.cmd e npm.cmd se necessário. Backend: 8080; frontend: 8081; PostgreSQL: 5432; RabbitMQ: 5672/15672.

Testes com broker real: habilite `RUN_RABBITMQ_TESTS=true` e execute `mvn -f backend/pom.xml -Dtest=RabbitMQIntegrationTest test`.

## Camadas e regras

Prefixo Java: `backend/src/main/java/br/com/desafio/compradireta/`.
`domain` define regras e portas; `adapter` depende do domínio e implementa REST/persistência/integrações; `application` conhece ambos e monta beans. Domínio NÃO importa adapter/application ou Spring/AMQP. Entidades JPA existentes são exceção real ao isolamento: preserve seus mapeamentos.

Leia em `.agents/rules/` antes de alterar cada assunto:

- `arquitetura.md`: localização e dependências de classes.
- `use-case.md`: ações, DTOs, converters, validação e extended use cases.
- `portas-e-adapters.md`: persistência e integrações externas.
- `injecao-dependencia.md`: factories e beans.
- `testes.md`: testes e regressão.
- `mensageria.md`: topologia, produtor, consumidor e reprocessamento.
- `persistencia.md`: JPA, Liquibase e dados de demonstração.

## Pronto e limites

Requisitos DEVEM ter testes significativos; execute a suíte completa e reporte bloqueios reais. Beans novos DEVEM estar nas factories; banco alterado DEVE ter changeset novo incluído no master. Valide três critérios e idempotência. Preserve frontend e endpoints existentes.

NÃO edite changesets aplicados, altere negócio, adicione Spring ao domínio ou dependências ao pom sem alinhamento com o usuário. NÃO refatore fora das features. Ambiguidades de negócio DEVEM ser esclarecidas antes de implementar o comportamento afetado.
