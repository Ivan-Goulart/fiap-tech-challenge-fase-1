package br.com.postech.techchallenge.usuario.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		@NotBlank @Schema(example = "maria.silva") String login,
		@NotBlank @Schema(example = "Senha@123") String senha
) {
}
