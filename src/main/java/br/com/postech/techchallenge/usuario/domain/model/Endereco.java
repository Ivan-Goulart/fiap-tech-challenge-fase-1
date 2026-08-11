package br.com.postech.techchallenge.usuario.domain.model;

public record Endereco(
		String rua,
		String numero,
		String complemento,
		String bairro,
		String cidade,
		String estado,
		String cep
) {
	public Endereco {
		exigirTexto(rua, "A rua é obrigatória.");
		exigirTexto(numero, "O número é obrigatório.");
		exigirTexto(bairro, "O bairro é obrigatório.");
		exigirTexto(cidade, "A cidade é obrigatória.");
		exigirTexto(estado, "O estado é obrigatório.");
		exigirTexto(cep, "O CEP é obrigatório.");
	}

	private static void exigirTexto(String valor, String mensagem) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(mensagem);
		}
	}
}
