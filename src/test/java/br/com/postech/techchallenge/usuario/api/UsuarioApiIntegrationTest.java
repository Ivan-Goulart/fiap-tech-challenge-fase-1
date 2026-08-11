package br.com.postech.techchallenge.usuario.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioApiIntegrationTest {
	@Autowired MockMvc mockMvc;

	@Test
	void deveDocumentarContratoOpenApiComRespostasEExemplos() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Tech Challenge API"))
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['post']['requestBody']['content']['application/json']['examples']").isMap())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['post']['responses']['201']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['post']['responses']['400']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['post']['responses']['409']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/autenticacoes/login']['post']['requestBody']['content']['application/json']['examples']").isMap())
				.andExpect(jsonPath("$['paths']['/api/v1/autenticacoes/login']['post']['responses']['200']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/autenticacoes/login']['post']['responses']['400']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/autenticacoes/login']['post']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['get']['responses']['200']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['get']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['get']['responses']['404']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['get']['responses']['200']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios']['get']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['requestBody']['content']['application/json']['examples']").isMap())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['responses']['200']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['responses']['400']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['responses']['404']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['put']['responses']['409']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}/senha']['patch']['requestBody']['content']['application/json']['examples']").isMap())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}/senha']['patch']['responses']['204']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}/senha']['patch']['responses']['400']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}/senha']['patch']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}/senha']['patch']['responses']['404']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['delete']['responses']['204']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['delete']['responses']['401']").exists())
				.andExpect(jsonPath("$['paths']['/api/v1/usuarios/{id}']['delete']['responses']['404']").exists());
	}

	@Test
	void deveCompletarFluxoDeCadastroAutenticacaoEAlteracaoDeSenha() throws Exception {

		var sufixo = Long.toUnsignedString(System.nanoTime());
		var email = "maria." + sufixo + "@email.com";
		var login = "maria." + sufixo;
		var cadastro = cadastroJson(email, login);

		var cadastroResult = mockMvc.perform(post("/api/v1/usuarios")
				.contentType(MediaType.APPLICATION_JSON).content(cadastro))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.tipoUsuario").value("CLIENTE"))
				.andReturn();
		Number idGerado = JsonPath.read(cadastroResult.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(cadastro))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		mockMvc.perform(post("/api/v1/usuarios")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nome\":\"\",\"email\":\"email-invalido\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Dados inválidos"))
				.andExpect(jsonPath("$.errors").isMap());

		var loginResult = mockMvc.perform(post("/api/v1/autenticacoes/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"%s\",\"senha\":\"Senha@123\"}".formatted(login)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tipoToken").value("Bearer"))
				.andReturn();
		String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.tokenAcesso");

		mockMvc.perform(get("/api/v1/usuarios").param("nome", "Maria"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/api/v1/usuarios").param("nome", "Maria")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].email").value(email));

		mockMvc.perform(patch("/api/v1/usuarios/{id}/senha", idGerado)
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"senhaAtual\":\"Senha@123\",\"novaSenha\":\"NovaSenha@456\"}"))
				.andExpect(status().isNoContent());

		mockMvc.perform(post("/api/v1/autenticacoes/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"%s\",\"senha\":\"NovaSenha@456\"}".formatted(login)))
				.andExpect(status().isOk());
	}

	private static String cadastroJson(String email, String login) {
		return """
				{
				  "nome":"Maria Silva",
				  "email":"%s",
				  "login":"%s",
				  "senha":"Senha@123",
				  "tipoUsuario":"CLIENTE",
				  "endereco":{
				    "rua":"Avenida Paulista",
				    "numero":"1000",
				    "bairro":"Bela Vista",
				    "cidade":"São Paulo",
				    "estado":"SP",
				    "cep":"01310-100"
				  }
				}
				""".formatted(email, login);
	}
}
