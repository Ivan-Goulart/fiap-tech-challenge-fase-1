package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.application.AtualizarUsuarioCommand;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarUsuarioRequest(
		@NotBlank @Size(max = 120) @Schema(example = "Maria Souza") String nome,
		@NotBlank @Email @Size(max = 180) @Schema(example = "maria.souza@email.com") String email,
		@NotBlank @Size(min = 3, max = 80) @Schema(example = "maria.souza") String login,
		@NotNull @Schema(example = "CLIENTE") TipoUsuario tipoUsuario,
		@NotNull @Valid EnderecoRequest endereco
) {
	public AtualizarUsuarioCommand paraCommand() {
		return new AtualizarUsuarioCommand(nome, email, login, tipoUsuario, endereco.paraDominio());
	}
}
