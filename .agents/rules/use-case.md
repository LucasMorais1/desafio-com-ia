# Use cases
Escopo: domain/usecase/**.
- Cada ação DEVE ter pacote próprio e executar; dependências finais DEVEM ser montadas por @Builder.
- Inputs/Outputs DEVEM seguir os DTOs Lombok existentes; converters DEVEM produzir Outputs. Ação que recebe somente ID NÃO precisa de Input artificial.
- Validações DEVEM usar Validator/NegocioException; recurso ausente DEVE gerar RecursoNaoEncontradoException.
- Regras compartilhadas DEVEM seguir extended use cases quando aplicável; apuração DEVE usar Strategy sem if/switch por critério no use case.
- Exemplo real: domain/usecase/compradireta/criar/CriarCompraDiretaUseCase.java, seu converter/ItemCompraDiretaConverter.java e domain/usecase/extended/compradireta/validarregras/ValidarRegrasCompraDiretaExtendedUseCaseImpl.java.
