package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.application.CriarUsuarioCommand;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarUsuarioRequest(
		@NotBlank @Size(max = 120) @Schema(example = "Maria Silva") String nome,
		@NotBlank @Email @Size(max = 180) @Schema(example = "maria@email.com") String email,
		@NotBlank @Size(min = 3, max = 80) @Schema(example = "maria.silva") String login,
		@NotBlank @Size(min = 8, max = 72) @Schema(example = "Senha@123") String senha,
		@NotNull @Schema(example = "CLIENTE") TipoUsuario tipoUsuario,
		@NotNull @Valid EnderecoRequest endereco
) {
	public CriarUsuarioCommand paraCommand() {
		return new CriarUsuarioCommand(nome, email, login, senha, tipoUsuario, endereco.paraDominio());
	}
}
