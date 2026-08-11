# Tech Challenge — Gestão de Restaurantes

Backend da Fase 1 da Pós-Tech, construído com Java 21, Spring Boot, PostgreSQL e arquitetura hexagonal em um monólito modular. Esta fase implementa cadastro e gestão de clientes e donos de restaurante, autenticação JWT e erros no padrão Problem Details.

## Entregáveis

- [Relatório técnico completo](docs/RELATORIO_TECNICO.md)
- [Evidências de validação](docs/evidencias/VALIDACAO.md)
- [Relatório técnico em PDF](output/pdf/TechChallenge_Fase1_Ivan_Anderson_RM375076.pdf)
- [Coleção Postman](postman/TechChallenge.postman_collection.json)

Integrante: **Ivan Anderson da Cruz Goulart — RM375076**.

Repositório público: <https://github.com/Ivan-Goulart/fiap-tech-challenge-fase-1>

## Funcionalidades

- Cadastro, consulta, busca por nome, atualização e exclusão de usuários.
- Tipos de usuário `CLIENTE` e `DONO_RESTAURANTE`.
- Identificador `Long` sequencial gerado pelo banco de dados.
- E-mail e login únicos, protegidos também por restrições no banco.
- Troca de senha em endpoint exclusivo, mediante confirmação da senha atual.
- Senhas armazenadas com BCrypt e autenticação por JWT HS256.
- Registro automático da data da última alteração.
- API versionada, Swagger/OpenAPI, Flyway e coleção Postman.

## Arquitetura

O projeto é um monólito modular organizado por funcionalidade. O módulo `usuario` possui um núcleo independente de framework e adaptadores nas bordas. Futuros módulos, como restaurante, cardápio e avaliação, podem repetir esse formato sem misturar suas regras.

```text
API REST ──> aplicação ──> domínio
                │            │
                └── portas <─┘
                     ▲
     persistência / JWT / BCrypt
```

```text
src/main/java/br/com/postech/techchallenge
├── common
│   └── exception
├── config
├── security
└── usuario
    ├── api
    │   └── dto
    ├── application
    ├── domain
    │   ├── exception
    │   ├── model
    │   └── repository
    └── infrastructure
        ├── persistence
        └── transaction
```

Responsabilidades:

- `domain`: entidades, regras, exceções e porta de repositório; não importa Spring, JPA ou classes HTTP.
- `application`: casos de uso e portas de BCrypt/JWT; contém Java puro e coordena o domínio.
- `api`: adaptador de entrada REST, DTOs, validação e mapeamento HTTP.
- `infrastructure`: adaptadores de persistência e fronteira transacional.
- `security` e `config`: configuração técnica e implementação de JWT/BCrypt.

As transações ficam no adaptador `UsuarioTransactionalFacade`, preservando `UsuarioService` livre de anotações do Spring.

## Modelo de dados

A migração inicial está em `src/main/resources/db/migration/V1__criar_usuarios.sql`.

```text
usuarios
├── id BIGINT identity (PK sequencial)
├── nome
├── email (UNIQUE)
├── login (UNIQUE)
├── senha_hash
├── tipo_usuario
├── rua, numero, complemento
├── bairro, cidade, estado, cep
├── data_ultima_alteracao
└── versao (concorrência otimista)
```

## Endpoints

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/v1/usuarios` | Público | Cadastra um usuário |
| POST | `/api/v1/autenticacoes/login` | Público | Valida credenciais e retorna JWT |
| GET | `/api/v1/usuarios/{id}` | JWT | Consulta pelo identificador |
| GET | `/api/v1/usuarios?nome=Maria` | JWT | Busca por nome; sem filtro, lista todos |
| PUT | `/api/v1/usuarios/{id}` | JWT | Atualiza dados sem alterar a senha |
| PATCH | `/api/v1/usuarios/{id}/senha` | JWT | Altera exclusivamente a senha |
| DELETE | `/api/v1/usuarios/{id}` | JWT | Exclui o usuário |

### Cadastro

```json
{
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "login": "maria.silva",
  "senha": "Senha@123",
  "tipoUsuario": "CLIENTE",
  "endereco": {
    "rua": "Avenida Paulista",
    "numero": "1000",
    "complemento": "Apto 42",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310-100"
  }
}
```

### Login

```json
{
  "login": "maria.silva",
  "senha": "Senha@123"
}
```

Use o valor de `tokenAcesso` retornado nas rotas protegidas:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Erro padronizado

```json
{
  "type": "https://techchallenge.local/problems/409",
  "title": "Conflito de dados",
  "status": 409,
  "detail": "O e-mail informado já está cadastrado.",
  "instance": "/api/v1/usuarios"
}
```

Erros de validação incluem também a propriedade `errors`, relacionando campo e mensagem.

## Executar com Docker Compose

Pré-requisito: Docker Desktop com o mecanismo Linux ativo.

1. Copie `.env.example` para `.env`.
2. Defina valores seguros para `POSTGRES_PASSWORD` e `JWT_SECRET`.
3. Execute:

```bash
docker compose up --build
```

A API estará em `http://localhost:8080`, o PostgreSQL em `localhost:5432` e o Swagger em `http://localhost:8080/swagger-ui.html`.

Para encerrar preservando o volume do banco:

```bash
docker compose down
```

## Executar localmente

Com Java 21 e PostgreSQL disponíveis:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/techchallenge"
$env:DB_USERNAME="techchallenge"
$env:DB_PASSWORD="techchallenge"
$env:JWT_SECRET="uma-chave-local-segura-com-pelo-menos-32-bytes"
.\mvnw.cmd spring-boot:run
```

## Testes

Os testes unitários e de integração usam H2 em memória:

```powershell
.\mvnw.cmd test
```

Eles validam regras dos casos de uso, identificador sequencial, cadastro, conflitos, autenticação JWT, autorização e troca de senha.

## Swagger e Postman

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Coleção: `postman/TechChallenge.postman_collection.json`

Importe a coleção no Postman e execute as requisições na ordem. Os scripts armazenam automaticamente `usuarioId`, `token`, `emailTeste` e `loginTeste`.

## Evolução nas próximas fases

- Criar cada novo contexto como módulo por funcionalidade.
- Adicionar mudanças de banco em novas migrações Flyway, sem reescrever uma migração já compartilhada.
- Manter regras de negócio no domínio/aplicação e integrações nos adaptadores.
- Se a escala exigir microsserviços, extrair módulos somente depois de limites e comunicação estarem claros.
- Em uma futura distribuição, substituir JWT simétrico por RSA ou provedor de identidade sem alterar o domínio de usuários.
