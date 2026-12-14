# Persistência
Escopo: entidades/data providers e backend/src/main/resources/migration/database/**.
- Banco alterado DEVE ter changeset novo incluído em master.xml; NÃO edite migrations aplicadas.
- ddl-auto DEVE permanecer validate; Liquibase DEVE controlar schema.
- Entidades DEVEM preservar Jakarta Persistence, Lombok e relacionamentos existentes.
- Idempotência DEVE ser protegida por unicidade no banco além da consulta prévia.
- Massa de demonstração DEVE cobrir três critérios, com convites e propostas válidos, sem alterar carga inicial.
- Exemplos reais: migration/database/master.xml, changelog-002-carga-dados.xml e domain/entity/entities/NotificacaoFornecedor.java.
