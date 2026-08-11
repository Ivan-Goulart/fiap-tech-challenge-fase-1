package br.com.postech.techchallenge.usuario.api;

import br.com.postech.techchallenge.config.OpenApiExamples;
import br.com.postech.techchallenge.usuario.api.dto.LoginRequest;
import br.com.postech.techchallenge.usuario.api.dto.LoginResponse;
import br.com.postech.techchallenge.usuario.application.AutenticacaoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/autenticacoes")
@Tag(name = "Autenticação", description = "Validação de login e emissão de JWT")
@SecurityRequirements
public class AutenticacaoController {
	private final AutenticacaoUseCase useCase;

	public AutenticacaoController(AutenticacaoUseCase useCase) { this.useCase = useCase; }

	@PostMapping("/login")
	@Operation(summary = "Validar login", description = "Retorna JWT quando login e senha são válidos.")
	@ApiResponse(responseCode = "200", description = "Login válido", content = @Content(
			mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class),
			examples = @ExampleObject(name = "Autenticação realizada", value = OpenApiExamples.LOGIN_RESPONSE)))
	@ApiResponse(responseCode = "400", description = "Login ou senha não informado", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Erro de validação", value = OpenApiExamples.ERRO_VALIDACAO_LOGIN)))
	@ApiResponse(responseCode = "401", description = "Login ou senha inválidos", content = @Content(
			mediaType = "application/problem+json",
			schema = @Schema(implementation = org.springframework.http.ProblemDetail.class),
			examples = @ExampleObject(name = "Credenciais inválidas", value = OpenApiExamples.ERRO_CREDENCIAIS)))
	public LoginResponse login(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					description = "Credenciais do usuário", required = true,
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = LoginRequest.class),
							examples = @ExampleObject(name = "Login", value = OpenApiExamples.LOGIN_REQUEST)))
			@Valid @RequestBody LoginRequest request) {
		return LoginResponse.de(useCase.autenticar(request.login(), request.senha()));
	}
}
