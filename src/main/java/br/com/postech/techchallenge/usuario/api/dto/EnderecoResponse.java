package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.domain.model.Endereco;

public record EnderecoResponse(
		String rua, String numero, String complemento, String bairro,
		String cidade, String estado, String cep
) {
	public static EnderecoResponse de(Endereco endereco) {
		return new EnderecoResponse(endereco.rua(), endereco.numero(), endereco.complemento(),
				endereco.bairro(), endereco.cidade(), endereco.estado(), endereco.cep());
	}
}
