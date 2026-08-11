# Evidências de validação

Data da execução: 11 de agosto de 2026.

## Docker e PostgreSQL

- PostgreSQL 17.10 em container saudável.
- API Spring Boot disponível em `http://localhost:8080`.
- Migração Flyway V1 `criar usuarios` aplicada e validada.
- OpenAPI disponível em `/v3/api-docs` com título `Tech Challenge API` e versão `v1`.
- Persistência comprovada após reiniciar apenas o container da API.

## Testes automatizados

- Maven/JUnit: 8 testes executados, 0 falhas e 0 erros.
- O teste de integração valida os exemplos e códigos de resposta publicados no OpenAPI.
- O teste de integração valida que erros de entrada retornam Problem Details com erros por campo.

## Collection Postman

Execução realizada com Newman 6.2.2 contra os containers reais:

| Métrica | Executado | Falhas |
|---|---:|---:|
| Requisições | 15 | 0 |
| Scripts de teste | 15 | 0 |
| Scripts de pré-requisição | 1 | 0 |
| Asserções | 24 | 0 |

Todos os cenários obrigatórios foram aprovados: cadastros válidos e inválidos, duplicidade, dois tipos de usuário, login válido e inválido, proteção JWT, busca por nome, consulta, atualização, troca de senha e exclusão.
