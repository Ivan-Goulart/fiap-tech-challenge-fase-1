package br.com.postech.techchallenge.usuario.api;

import br.com.postech.techchallenge.config.OpenApiExamples;
import br.com.postech.techchallenge.usuario.api.dto.AlterarSenhaRequest;
import br.com.postech.techchallenge.usuario.api.dto.AtualizarUsuarioRequest;
import br.com.postech.techchallenge.usuario.api.dto.CriarUsuarioRequest;
import br.com.postech.techchallenge.usuario.api.dto.UsuarioResponse;
import br.com.postech.techchallenge.usuario.application.UsuarioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuários", description = "Cadastro e gestão de clientes e donos de restaurante")
public class UsuarioController {
	private final UsuarioUseCase useCase;

	public UsuarioController(UsuarioUseCase useCase) { this.useCase = useCase; }

	@PostMapping
	@SecurityRequirements
	@Operation(summary = "Cadastrar usuário", description = "Endpoint público. E-mail e login devem ser únicos.")
	@ApiResponse(responseCode = "201", description = "Usuário cadastrado", content = @Content(
			mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class),
			examples = @ExampleObject(name = "Usuário criado", value = OpenApiExamples.USUARIO_RESPONSE)))
	@ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Erro de validação", value = OpenApiExamples.ERRO_VALIDACAO)))
	@ApiResponse(responseCode = "409", description = "E-mail ou login já cadastrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "E-mail duplicado", value = OpenApiExamples.ERRO_CONFLITO)))
	public ResponseEntity<UsuarioResponse> criar(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Dados do cliente ou dono de restaurante", required = true,
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = CriarUsuarioRequest.class),
							examples = @ExampleObject(name = "Cliente", value = OpenApiExamples.CRIAR_USUARIO_REQUEST)))
			@Valid @RequestBody CriarUsuarioRequest request) {
		var response = UsuarioResponse.de(useCase.criar(request.paraCommand()));
		var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(response.id()).toUri();
		return ResponseEntity.created(location).body(response);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Buscar usuário pelo identificador")
	@ApiResponse(responseCode = "200", description = "Usuário encontrado", content = @Content(
			mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class),
			examples = @ExampleObject(name = "Usuário", value = OpenApiExamples.USUARIO_RESPONSE)))
	@ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Token inválido", value = OpenApiExamples.ERRO_TOKEN)))
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Identificador inexistente", value = OpenApiExamples.ERRO_NAO_ENCONTRADO)))
	public UsuarioResponse buscarPorId(@PathVariable Long id) { return UsuarioResponse.de(useCase.buscarPorId(id)); }

	@GetMapping
	@Operation(summary = "Buscar usuários pelo nome", description = "Sem nome, lista todos os usuários.")
	@ApiResponse(responseCode = "200", description = "Lista de usuários", content = @Content(
			mediaType = "application/json",
			array = @ArraySchema(schema = @Schema(implementation = UsuarioResponse.class)),
			examples = @ExampleObject(name = "Resultado da busca", value = OpenApiExamples.LISTA_USUARIOS_RESPONSE)))
	@ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Token inválido", value = OpenApiExamples.ERRO_TOKEN)))
	public List<UsuarioResponse> buscar(@RequestParam(defaultValue = "") String nome) {
		return useCase.buscarPorNome(nome).stream().map(UsuarioResponse::de).toList();
	}

	@PutMapping("/{id}")
	@Operation(summary = "Atualizar dados do usuário", description = "Não altera senha; use o endpoint exclusivo.")
	@ApiResponse(responseCode = "200", description = "Usuário atualizado", content = @Content(
			mediaType = "application/json", schema = @Schema(implementation = UsuarioResponse.class),
			examples = @ExampleObject(name = "Usuário atualizado", value = OpenApiExamples.USUARIO_ATUALIZADO_RESPONSE)))
	@ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Erro de validação", value = OpenApiExamples.ERRO_VALIDACAO_ATUALIZACAO)))
	@ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Token inválido", value = OpenApiExamples.ERRO_TOKEN)))
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Identificador inexistente", value = OpenApiExamples.ERRO_NAO_ENCONTRADO)))
	@ApiResponse(responseCode = "409", description = "E-mail ou login já cadastrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "E-mail duplicado", value = OpenApiExamples.ERRO_CONFLITO_ATUALIZACAO)))
	public UsuarioResponse atualizar(@PathVariable Long id,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Dados cadastrais completos, sem senha", required = true,
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = AtualizarUsuarioRequest.class),
							examples = @ExampleObject(name = "Atualização", value = OpenApiExamples.ATUALIZAR_USUARIO_REQUEST)))
			@Valid @RequestBody AtualizarUsuarioRequest request) {
		return UsuarioResponse.de(useCase.atualizar(id, request.paraCommand()));
	}

	@PatchMapping("/{id}/senha")
	@Operation(summary = "Trocar senha", description = "Valida a senha atual antes de gravar a nova senha.")
	@ApiResponse(responseCode = "204", description = "Senha alterada; resposta sem corpo")
	@ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Erro de validação", value = OpenApiExamples.ERRO_VALIDACAO_SENHA)))
	@ApiResponse(responseCode = "401", description = "Token inválido ou senha atual incorreta", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = {
					@ExampleObject(name = "Token inválido", value = OpenApiExamples.ERRO_TOKEN),
					@ExampleObject(name = "Senha atual incorreta", value = OpenApiExamples.ERRO_SENHA_ATUAL)
			}))
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Identificador inexistente", value = OpenApiExamples.ERRO_NAO_ENCONTRADO_SENHA)))
	public ResponseEntity<Void> alterarSenha(@PathVariable Long id,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Senha atual e nova senha", required = true,
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = AlterarSenhaRequest.class),
							examples = @ExampleObject(name = "Troca de senha", value = OpenApiExamples.ALTERAR_SENHA_REQUEST)))
			@Valid @RequestBody AlterarSenhaRequest request) {
		useCase.alterarSenha(id, request.senhaAtual(), request.novaSenha());
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Excluir usuário")
	@ApiResponse(responseCode = "204", description = "Usuário excluído; resposta sem corpo")
	@ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Token inválido", value = OpenApiExamples.ERRO_TOKEN)))
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Identificador inexistente", value = OpenApiExamples.ERRO_NAO_ENCONTRADO)))
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		useCase.excluir(id);
		return ResponseEntity.noContent().build();
	}
}
