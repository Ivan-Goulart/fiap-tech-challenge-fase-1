package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoRequest(
		@NotBlank @Size(max = 120) @Schema(example = "Avenida Paulista") String rua,
		@NotBlank @Size(max = 20) @Schema(example = "1000") String numero,
		@Size(max = 80) @Schema(example = "Apto 42") String complemento,
		@NotBlank @Size(max = 80) @Schema(example = "Bela Vista") String bairro,
		@NotBlank @Size(max = 80) @Schema(example = "São Paulo") String cidade,
		@NotBlank @Pattern(regexp = "(?i)[A-Z]{2}", message = "deve conter a sigla da UF com 2 letras")
		@Schema(example = "SP") String estado,
		@NotBlank @Pattern(regexp = "\\d{5}-?\\d{3}", message = "deve possuir 8 dígitos")
		@Schema(example = "01310-100") String cep
) {
	public Endereco paraDominio() { return new Endereco(rua, numero, complemento, bairro, cidade, estado, cep); }
}
