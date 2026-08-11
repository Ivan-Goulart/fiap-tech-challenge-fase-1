package br.com.postech.techchallenge.config;

public final class OpenApiExamples {
	public static final String CRIAR_USUARIO_REQUEST = """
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
			""";

	public static final String ATUALIZAR_USUARIO_REQUEST = """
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
			""";

	public static final String ALTERAR_SENHA_REQUEST = """
			{
			  "senhaAtual": "Senha@123",
			  "novaSenha": "NovaSenha@456"
			}
			""";

	public static final String LOGIN_REQUEST = """
			{
			  "login": "maria.silva",
			  "senha": "Senha@123"
			}
			""";

	public static final String USUARIO_RESPONSE = """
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
			""";

	public static final String LISTA_USUARIOS_RESPONSE = "[" + USUARIO_RESPONSE + "]";

	public static final String USUARIO_ATUALIZADO_RESPONSE = """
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
			""";

	public static final String LOGIN_RESPONSE = """
			{
			  "tipoToken": "Bearer",
			  "tokenAcesso": "eyJhbGciOiJIUzI1NiJ9...",
			  "expiraEm": "2026-08-11T19:00:00Z",
			  "usuario":
			""" + USUARIO_RESPONSE + "}";

	public static final String ERRO_VALIDACAO = """
			{
			  "type": "https://techchallenge.local/problems/400",
			  "title": "Dados inválidos",
			  "status": 400,
			  "detail": "Um ou mais campos não passaram pela validação.",
			  "instance": "/api/v1/usuarios",
			  "errors": {
			    "email": "deve ser um endereço de e-mail bem formado"
			  }
			}
			""";

	public static final String ERRO_CONFLITO = """
			{
			  "type": "https://techchallenge.local/problems/409",
			  "title": "Conflito de dados",
			  "status": 409,
			  "detail": "O e-mail informado já está cadastrado.",
			  "instance": "/api/v1/usuarios"
			}
			""";

	public static final String ERRO_CONFLITO_ATUALIZACAO = """
			{
			  "type": "https://techchallenge.local/problems/409",
			  "title": "Conflito de dados",
			  "status": 409,
			  "detail": "O e-mail informado já está cadastrado.",
			  "instance": "/api/v1/usuarios/1"
			}
			""";

	public static final String ERRO_NAO_ENCONTRADO = """
			{
			  "type": "https://techchallenge.local/problems/404",
			  "title": "Usuário não encontrado",
			  "status": 404,
			  "detail": "Usuário não encontrado: 999",
			  "instance": "/api/v1/usuarios/999"
			}
			""";

	public static final String ERRO_CREDENCIAIS = """
			{
			  "type": "https://techchallenge.local/problems/401",
			  "title": "Credenciais inválidas",
			  "status": 401,
			  "detail": "Login ou senha inválidos.",
			  "instance": "/api/v1/autenticacoes/login"
			}
			""";

	public static final String ERRO_VALIDACAO_LOGIN = """
			{
			  "type": "https://techchallenge.local/problems/400",
			  "title": "Dados inválidos",
			  "status": 400,
			  "detail": "Um ou mais campos não passaram pela validação.",
			  "instance": "/api/v1/autenticacoes/login",
			  "errors": {
			    "login": "não deve estar em branco"
			  }
			}
			""";

	public static final String ERRO_VALIDACAO_ATUALIZACAO = """
			{
			  "type": "https://techchallenge.local/problems/400",
			  "title": "Dados inválidos",
			  "status": 400,
			  "detail": "Um ou mais campos não passaram pela validação.",
			  "instance": "/api/v1/usuarios/1",
			  "errors": {
			    "email": "deve ser um endereço de e-mail bem formado"
			  }
			}
			""";

	public static final String ERRO_VALIDACAO_SENHA = """
			{
			  "type": "https://techchallenge.local/problems/400",
			  "title": "Dados inválidos",
			  "status": 400,
			  "detail": "Um ou mais campos não passaram pela validação.",
			  "instance": "/api/v1/usuarios/1/senha",
			  "errors": {
			    "novaSenha": "o tamanho deve estar entre 8 e 72"
			  }
			}
			""";

	public static final String ERRO_SENHA_ATUAL = """
			{
			  "type": "https://techchallenge.local/problems/401",
			  "title": "Credenciais inválidas",
			  "status": 401,
			  "detail": "A senha atual é inválida.",
			  "instance": "/api/v1/usuarios/1/senha"
			}
			""";

	public static final String ERRO_NAO_ENCONTRADO_SENHA = """
			{
			  "type": "https://techchallenge.local/problems/404",
			  "title": "Usuário não encontrado",
			  "status": 404,
			  "detail": "Usuário não encontrado: 999",
			  "instance": "/api/v1/usuarios/999/senha"
			}
			""";

	public static final String ERRO_TOKEN = """
			{
			  "type": "about:blank",
			  "title": "Não autorizado",
			  "status": 401,
			  "detail": "É necessário informar um token JWT válido."
			}
			""";

	private OpenApiExamples() { }
}
