# Relatório Técnico — Tech Challenge Fase 1

## Identificação

- **Aluno:** Ivan Anderson da Cruz Goulart
- **RM:** RM375076
- **Projeto:** Backend para gestão compartilhada de restaurantes
- **Fase:** 1
- **Repositório:** <https://github.com/Ivan-Goulart/fiap-tech-challenge-fase-1>

## 1. Visão geral

O projeto implementa uma API REST para cadastro e gestão de usuários de uma plataforma compartilhada por restaurantes. Nesta fase, o sistema contempla obrigatoriamente os perfis `CLIENTE` e `DONO_RESTAURANTE` e oferece cadastro, consulta, busca por nome, atualização, exclusão, troca de senha e validação de login.

A aplicação foi desenvolvida com Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, PostgreSQL, Flyway, Spring Security, JWT, BCrypt, Bean Validation, Swagger/OpenAPI, Docker e Docker Compose. Os erros da API seguem o formato Problem Details, com conteúdo `application/problem+json`.

Além dos requisitos obrigatórios, o projeto inclui autenticação stateless com JWT, armazenamento de senhas com BCrypt, controle de concorrência otimista e testes automatizados.

## 2. Arquitetura da aplicação

A solução utiliza um monólito modular com princípios de arquitetura hexagonal. O módulo `usuario` concentra a funcionalidade da primeira fase e separa as regras de negócio das tecnologias utilizadas nas bordas da aplicação.

```mermaid
flowchart LR
    C[Cliente HTTP / Postman / Swagger] --> SC[Spring Security<br/>validação do JWT]
    SC --> API[Controllers REST<br/>DTOs e Bean Validation]
    API --> UC[Casos de uso<br/>UsuarioUseCase e AutenticacaoUseCase]
    UC --> DOM[Domínio<br/>Usuario, Endereco e TipoUsuario]
    UC --> PORTS[Portas<br/>UsuarioRepository,<br/>CodificadorSenha e ProvedorToken]
    PORTS --> JPA[Adaptador JPA]
    PORTS --> BC[Adaptador BCrypt]
    PORTS --> JWT[Adaptador JWT]
    JPA --> PG[(PostgreSQL)]
    FLY[Flyway] --> PG
```

### 2.1 Responsabilidades das camadas

| Camada | Responsabilidade |
|---|---|
| `usuario.domain` | Entidades, objetos de valor, enumerações, regras e interfaces de repositório. Não depende de Spring, JPA ou HTTP. |
| `usuario.application` | Casos de uso de usuários e autenticação. Coordena o domínio por meio de portas. |
| `usuario.api` | Controllers REST, DTOs, validação das entradas e transformação das respostas HTTP. |
| `usuario.infrastructure` | Implementação de persistência JPA, mapeamento entre domínio e banco e fronteira transacional. |
| `security` | Implementações técnicas de BCrypt, emissão e validação de JWT e proteção das rotas. |
| `config` | Configuração dos componentes da aplicação e do contrato OpenAPI. |
| `common.exception` | Tratamento global de exceções e respostas Problem Details. |

Os controllers dependem das interfaces dos casos de uso, enquanto o domínio não conhece detalhes de HTTP ou persistência. A implementação `UsuarioTransactionalFacade` delimita as transações sem introduzir anotações Spring no serviço de aplicação.

## 3. Modelagem do domínio

```mermaid
classDiagram
    class Usuario {
        -Long id
        -String nome
        -String email
        -String login
        -String senhaHash
        -TipoUsuario tipoUsuario
        -Endereco endereco
        -Instant dataUltimaAlteracao
        -Long versao
        +atualizarDados()
        +alterarSenha()
    }

    class Endereco {
        +String rua
        +String numero
        +String complemento
        +String bairro
        +String cidade
        +String estado
        +String cep
    }

    class TipoUsuario {
        <<enumeration>>
        CLIENTE
        DONO_RESTAURANTE
    }

    Usuario *-- "1" Endereco : possui
    Usuario --> "1" TipoUsuario : classificado como
```

### 3.1 Entidade `Usuario`

`Usuario` representa tanto um cliente quanto um dono de restaurante. O identificador é gerado pelo banco, e-mail e login são normalizados para letras minúsculas, a senha é armazenada somente como hash BCrypt e nunca é devolvida pela API. O campo `dataUltimaAlteracao` é preenchido no cadastro e atualizado quando os dados cadastrais ou a senha são alterados.

Os tipos aceitos são:

- `CLIENTE`;
- `DONO_RESTAURANTE`.

### 3.2 Objeto `Endereco`

`Endereco` pertence a um único usuário e é persistido na própria tabela `usuarios`, por meio de um objeto JPA incorporado. Não existe uma tabela separada de endereços nesta fase. Rua, número, bairro, cidade, estado e CEP são obrigatórios; complemento é opcional. O estado é normalizado para duas letras maiúsculas e o CEP é armazenado somente com oito dígitos.

## 4. Contrato da API

Todos os endpoints possuem o prefixo de versionamento `/api/v1`. Cadastro e login são públicos. As demais operações exigem o cabeçalho:

```http
Authorization: Bearer <token-jwt>
```

| Método | Endpoint | Acesso | Sucesso | Descrição |
|---|---|---|---|---|
| `POST` | `/api/v1/usuarios` | Público | `201 Created` | Cadastra cliente ou dono de restaurante. |
| `POST` | `/api/v1/autenticacoes/login` | Público | `200 OK` | Valida login e senha e emite um JWT. |
| `GET` | `/api/v1/usuarios/{id}` | JWT | `200 OK` | Consulta um usuário pelo identificador. |
| `GET` | `/api/v1/usuarios?nome={nome}` | JWT | `200 OK` | Busca usuários pelo nome; sem filtro, lista todos. |
| `PUT` | `/api/v1/usuarios/{id}` | JWT | `200 OK` | Atualiza os dados do usuário sem alterar a senha. |
| `PATCH` | `/api/v1/usuarios/{id}/senha` | JWT | `204 No Content` | Troca exclusivamente a senha. |
| `DELETE` | `/api/v1/usuarios/{id}` | JWT | `204 No Content` | Exclui o usuário. |

## 5. Exemplos de requisições e respostas

Os exemplos utilizam `http://localhost:8080` como endereço da aplicação. Datas são representadas no padrão ISO 8601 e registradas em UTC.

### 5.1 Cadastrar usuário

**Requisição**

```http
POST /api/v1/usuarios HTTP/1.1
Host: localhost:8080
Content-Type: application/json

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

**Resposta — `201 Created`**

```http
Location: http://localhost:8080/api/v1/usuarios/1
Content-Type: application/json
```

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "login": "maria.silva",
  "tipoUsuario": "CLIENTE",
  "endereco": {
    "rua": "Avenida Paulista",
    "numero": "1000",
    "complemento": "Apto 42",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310100"
  },
  "dataUltimaAlteracao": "2026-08-11T17:00:00Z"
}
```

Possíveis erros: `400 Bad Request` para campos inválidos e `409 Conflict` quando o e-mail ou login já estiver cadastrado.

### 5.2 Validar login

**Requisição**

```http
POST /api/v1/autenticacoes/login HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "login": "maria.silva",
  "senha": "Senha@123"
}
```

**Resposta — `200 OK`**

```json
{
  "tipoToken": "Bearer",
  "tokenAcesso": "eyJhbGciOiJIUzI1NiJ9...",
  "expiraEm": "2026-08-11T19:00:00Z",
  "usuario": {
    "id": 1,
    "nome": "Maria Silva",
    "email": "maria@email.com",
    "login": "maria.silva",
    "tipoUsuario": "CLIENTE",
    "endereco": {
      "rua": "Avenida Paulista",
      "numero": "1000",
      "complemento": "Apto 42",
      "bairro": "Bela Vista",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "01310100"
    },
    "dataUltimaAlteracao": "2026-08-11T17:00:00Z"
  }
}
```

Login inexistente ou senha incorreta produz `401 Unauthorized` sem revelar qual credencial falhou.

### 5.3 Consultar usuário pelo identificador

**Requisição**

```http
GET /api/v1/usuarios/1 HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Resposta — `200 OK`**

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "login": "maria.silva",
  "tipoUsuario": "CLIENTE",
  "endereco": {
    "rua": "Avenida Paulista",
    "numero": "1000",
    "complemento": "Apto 42",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310100"
  },
  "dataUltimaAlteracao": "2026-08-11T17:00:00Z"
}
```

Um identificador inexistente produz `404 Not Found`. Token ausente ou inválido produz `401 Unauthorized`.

### 5.4 Buscar usuários pelo nome

A busca é parcial, não diferencia letras maiúsculas de minúsculas e ordena os resultados pelo nome. Quando o parâmetro `nome` é omitido, todos os usuários são retornados.

**Requisição**

```http
GET /api/v1/usuarios?nome=Maria HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Resposta — `200 OK`**

```json
[
  {
    "id": 1,
    "nome": "Maria Silva",
    "email": "maria@email.com",
    "login": "maria.silva",
    "tipoUsuario": "CLIENTE",
    "endereco": {
      "rua": "Avenida Paulista",
      "numero": "1000",
      "complemento": "Apto 42",
      "bairro": "Bela Vista",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "01310100"
    },
    "dataUltimaAlteracao": "2026-08-11T17:00:00Z"
  }
]
```

Quando não existem correspondências, a API responde `200 OK` com uma lista vazia: `[]`.

### 5.5 Atualizar dados do usuário

Esse endpoint não recebe senha. Todos os dados cadastrais exigidos devem ser enviados porque a operação utiliza `PUT`.

**Requisição**

```http
PUT /api/v1/usuarios/1 HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "nome": "Maria Souza",
  "email": "maria.souza@email.com",
  "login": "maria.souza",
  "tipoUsuario": "CLIENTE",
  "endereco": {
    "rua": "Avenida Paulista",
    "numero": "2000",
    "complemento": "Apto 10",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310-100"
  }
}
```

**Resposta — `200 OK`**

```json
{
  "id": 1,
  "nome": "Maria Souza",
  "email": "maria.souza@email.com",
  "login": "maria.souza",
  "tipoUsuario": "CLIENTE",
  "endereco": {
    "rua": "Avenida Paulista",
    "numero": "2000",
    "complemento": "Apto 10",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01310100"
  },
  "dataUltimaAlteracao": "2026-08-11T17:30:00Z"
}
```

Possíveis erros: `400 Bad Request`, `401 Unauthorized`, `404 Not Found` e `409 Conflict`.

### 5.6 Alterar senha

**Requisição**

```http
PATCH /api/v1/usuarios/1/senha HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "senhaAtual": "Senha@123",
  "novaSenha": "NovaSenha@456"
}
```

**Resposta — `204 No Content`**

A operação bem-sucedida não possui corpo de resposta. A nova senha é codificada com BCrypt e `dataUltimaAlteracao` é atualizada. Senha atual incorreta produz `401 Unauthorized`; usuário inexistente produz `404 Not Found`.

### 5.7 Excluir usuário

**Requisição**

```http
DELETE /api/v1/usuarios/1 HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Resposta — `204 No Content`**

A operação bem-sucedida não possui corpo de resposta. Usuário inexistente produz `404 Not Found`, e token ausente ou inválido produz `401 Unauthorized`.

### 5.8 Respostas de erro padronizadas

As exceções são transformadas em Problem Details. O exemplo abaixo representa uma tentativa de cadastrar um e-mail já existente.

```http
HTTP/1.1 409 Conflict
Content-Type: application/problem+json
```

```json
{
  "type": "https://techchallenge.local/problems/409",
  "title": "Conflito de dados",
  "status": 409,
  "detail": "O e-mail informado já está cadastrado.",
  "instance": "/api/v1/usuarios"
}
```

Erros de validação incluem a propriedade adicional `errors`, relacionando cada campo inválido à sua mensagem.

```json
{
  "type": "https://techchallenge.local/problems/400",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos não passaram pela validação.",
  "instance": "/api/v1/usuarios",
  "errors": {
    "nome": "não deve estar em branco",
    "email": "deve ser um endereço de e-mail bem formado"
  }
}
```

## 6. Swagger/OpenAPI

O contrato OpenAPI é gerado automaticamente pelo Springdoc a partir dos controllers, DTOs, anotações de validação e exemplos configurados no código. O Swagger permite consultar o contrato, visualizar os modelos e executar requisições diretamente pelo navegador.

- Swagger UI: `http://localhost:8080/swagger-ui.html`;
- contrato OpenAPI JSON: `http://localhost:8080/v3/api-docs`;
- esquema de segurança: HTTP Bearer com JWT;
- versão documentada: `v1`.

Para testar uma rota protegida no Swagger, deve-se primeiro executar o login, copiar `tokenAcesso`, selecionar **Authorize** e informar o token. A interface adicionará o cabeçalho Bearer às chamadas seguintes.

O contrato publicado em `/v3/api-docs` foi validado automaticamente pelo teste de integração. A verificação confirma o título `Tech Challenge API`, a versão `v1`, os exemplos completos dos corpos de requisição e as respostas documentadas para todas as operações, incluindo os códigos `200`, `201`, `204`, `400`, `401`, `404` e `409` conforme cada endpoint.

## 7. Estrutura do banco de dados

O PostgreSQL é o banco relacional da aplicação. O Flyway aplica a migração `V1__criar_usuarios.sql`, e o Hibernate utiliza `ddl-auto: validate` para verificar se o mapeamento JPA corresponde ao esquema existente.

### 7.1 Tabela `usuarios`

| Coluna | Tipo PostgreSQL | Nulo | Restrições/função |
|---|---|---|---|
| `id` | `BIGINT` | Não | Chave primária e identity gerada pelo banco. |
| `nome` | `VARCHAR(120)` | Não | Nome do usuário. |
| `email` | `VARCHAR(180)` | Não | Valor único pela constraint `uk_usuarios_email`. |
| `login` | `VARCHAR(80)` | Não | Valor único pela constraint `uk_usuarios_login`. |
| `senha_hash` | `VARCHAR(100)` | Não | Hash BCrypt; a senha em texto puro não é armazenada. |
| `tipo_usuario` | `VARCHAR(30)` | Não | Aceita somente `CLIENTE` ou `DONO_RESTAURANTE`. |
| `rua` | `VARCHAR(120)` | Não | Rua do endereço incorporado. |
| `numero` | `VARCHAR(20)` | Não | Número do endereço. |
| `complemento` | `VARCHAR(80)` | Sim | Informação complementar. |
| `bairro` | `VARCHAR(80)` | Não | Bairro do endereço. |
| `cidade` | `VARCHAR(80)` | Não | Cidade do endereço. |
| `estado` | `VARCHAR(2)` | Não | Sigla da unidade federativa. |
| `cep` | `VARCHAR(8)` | Não | CEP normalizado, somente com dígitos. |
| `data_ultima_alteracao` | `TIMESTAMP WITH TIME ZONE` | Não | Instante do cadastro ou da última alteração. |
| `versao` | `BIGINT` | Não | Controle de concorrência otimista, com valor inicial `0`. |

Além das constraints de chave primária, unicidade e tipo de usuário, existe o índice `idx_usuarios_nome_lower` sobre `LOWER(nome)` para auxiliar a busca por nome sem diferenciação entre maiúsculas e minúsculas.

## 8. Variáveis de ambiente

### 8.1 Variáveis usadas pelo Docker Compose

| Variável | Obrigatoriedade | Padrão de desenvolvimento | Descrição |
|---|---|---|---|
| `POSTGRES_DB` | Opcional | `techchallenge` | Nome do banco criado pelo container PostgreSQL. |
| `POSTGRES_USER` | Opcional | `techchallenge` | Usuário do PostgreSQL. |
| `POSTGRES_PASSWORD` | Recomendada | `techchallenge` | Senha do PostgreSQL. Deve ser substituída fora do ambiente local. |
| `JWT_SECRET` | Recomendada | Chave de desenvolvimento do Compose | Segredo usado no JWT HS256. Deve possuir pelo menos 32 bytes. |

O Compose monta automaticamente as variáveis internas da API:

- `DB_URL=jdbc:postgresql://postgres:5432/${POSTGRES_DB}`;
- `DB_USERNAME=${POSTGRES_USER}`;
- `DB_PASSWORD=${POSTGRES_PASSWORD}`.

### 8.2 Outras configurações da aplicação

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/techchallenge` | URL JDBC usada quando a aplicação roda fora do Compose. |
| `DB_USERNAME` | `techchallenge` | Usuário JDBC. |
| `DB_PASSWORD` | `techchallenge` | Senha JDBC. |
| `SERVER_PORT` | `8080` | Porta HTTP da aplicação. |
| `JWT_ISSUER` | `techchallenge-api` | Emissor registrado nos tokens. |
| `JWT_SECRET` | Chave local de desenvolvimento | Segredo do algoritmo HS256, com no mínimo 32 bytes. |
| `JWT_EXPIRATION` | `PT2H` | Tempo de validade do token no formato ISO 8601 Duration. |

O arquivo `.env` não deve ser versionado. O projeto fornece `.env.example` como modelo seguro para configuração local.

Exemplo de `.env`:

```dotenv
POSTGRES_DB=techchallenge
POSTGRES_USER=techchallenge
POSTGRES_PASSWORD=substitua-por-uma-senha-forte
JWT_SECRET=substitua-por-uma-chave-aleatoria-com-pelo-menos-32-bytes
```

## 9. Execução completa com Docker Compose

### 9.1 Pré-requisitos

- Docker Desktop ou Docker Engine em execução;
- Docker Compose v2, acessível pelo comando `docker compose`;
- portas `8080` e `5432` disponíveis.

### 9.2 Preparar as variáveis

No PowerShell, na raiz do projeto:

```powershell
Copy-Item .env.example .env
```

Edite `.env` e substitua `POSTGRES_PASSWORD` e `JWT_SECRET` por valores seguros. A chave JWT deve conter pelo menos 32 bytes.

### 9.3 Validar a configuração

```powershell
docker compose config
```

Esse comando resolve as variáveis e valida a sintaxe antes da criação dos containers.

### 9.4 Construir e iniciar os serviços

```powershell
docker compose up --build -d
```

O processo realiza as seguintes etapas:

1. baixa a imagem `postgres:17-alpine`;
2. constrói a aplicação em uma imagem Java 21 com múltiplos estágios;
3. inicia o PostgreSQL e aguarda o healthcheck `pg_isready`;
4. inicia a API;
5. executa a migração Flyway;
6. valida o esquema com Hibernate.

### 9.5 Conferir containers e logs

```powershell
docker compose ps
docker compose logs api
docker compose logs postgres
```

O serviço `postgres` deve aparecer como saudável e a API deve apresentar a mensagem de inicialização do Spring Boot sem erros de migração ou conexão.

### 9.6 Validar a aplicação

```powershell
Invoke-WebRequest http://localhost:8080/v3/api-docs
```

Também é possível abrir no navegador:

```text
http://localhost:8080/swagger-ui.html
```

Depois disso, os fluxos podem ser executados pelo Swagger ou importando a collection `postman/TechChallenge.postman_collection.json` no Postman.

### 9.7 Encerrar os serviços

Para encerrar os containers preservando os dados do PostgreSQL:

```powershell
docker compose down
```

Para remover também o volume e apagar os dados locais, use somente quando desejar reinicializar completamente o banco:

```powershell
docker compose down -v
```

### 9.8 Resultado da validação com containers reais

Em 11 de agosto de 2026, a imagem da API foi construída e os serviços foram iniciados pelo arquivo `docker-compose.yml`. O ambiente apresentou o seguinte resultado:

| Verificação | Resultado |
|---|---|
| PostgreSQL | Versão 17.10, container saudável. |
| API | Spring Boot iniciado na porta `8080`. |
| Flyway | Migração V1 `criar usuarios` validada com sucesso. |
| Hibernate | Mapeamento JPA validado contra o PostgreSQL. |
| OpenAPI | `/v3/api-docs` respondeu `200 OK`, título `Tech Challenge API`, versão `v1`. |
| Persistência | Usuário criado, API reiniciada e o mesmo registro consultado novamente com sucesso. |
| Volume | Dados preservados no volume `techchallenge_postgres_data`. |

## 10. Collection Postman

A collection `postman/TechChallenge.postman_collection.json` contém 15 requisições organizadas na ordem de execução. Scripts geram e armazenam automaticamente e-mail, login, identificador do usuário e JWT.

Os cenários incluem:

- cadastro válido de cliente;
- tentativa com e-mail duplicado;
- tentativa com campos inválidos;
- cadastro de dono de restaurante;
- login válido e inválido;
- acesso sem JWT;
- busca por nome e consulta por identificador;
- atualização válida e tentativa para usuário inexistente;
- troca de senha válida e senha atual incorreta;
- autenticação com a nova senha;
- exclusão do usuário.

### 10.1 Resultado da execução da collection

A collection foi executada contra a API e o PostgreSQL reais com Newman 6.2.2, que utiliza o mesmo formato JSON do Postman.

| Métrica | Executado | Falhas |
|---|---:|---:|
| Iterações | 1 | 0 |
| Requisições | 15 | 0 |
| Scripts de teste | 15 | 0 |
| Scripts de pré-requisição | 1 | 0 |
| Asserções | 24 | 0 |

Foram comprovados os códigos de sucesso e erro esperados, o formato Problem Details, a emissão do JWT, a busca por nome, a atualização cadastral, a troca de senha e a exclusão. O relatório JUnit bruto da execução é gerado em `target/newman-report.xml`.

## 11. Testes e qualidade

Os testes automatizados utilizam JUnit, Mockito, MockMvc e H2 em memória no modo de compatibilidade com PostgreSQL. Existem testes unitários para os serviços de usuário e autenticação e um teste de integração do fluxo HTTP com Spring Boot.

Para executar:

```powershell
.\mvnw.cmd test
```

Na verificação realizada em 11 de agosto de 2026, foram executados 8 testes, todos aprovados, sem falhas ou erros. Um dos testes de integração valida especificamente a presença, no contrato OpenAPI, dos exemplos de requisição e dos códigos de resposta documentados para todas as operações. Também foi validada com sucesso a configuração produzida por `docker compose config`.

## 12. Conclusão

A aplicação atende aos requisitos funcionais da primeira fase: gerencia os dois tipos obrigatórios de usuário, registra a última alteração, mantém e-mail único, separa atualização cadastral de troca de senha, busca usuários pelo nome e valida login e senha. A solução utiliza API versionada, respostas Problem Details, banco PostgreSQL, Swagger, Postman e Docker Compose.

A arquitetura preserva as regras de negócio independentes dos frameworks e permite que futuros módulos de restaurantes, cardápios, pedidos e avaliações sejam adicionados sem misturar responsabilidades com o módulo de usuários.
