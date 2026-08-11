package br.com.postech.techchallenge.usuario.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaRequest(
		@NotBlank @Schema(example = "Senha@123") String senhaAtual,
		@NotBlank @Size(min = 8, max = 72) @Schema(example = "NovaSenha@456") String novaSenha
) {
}
