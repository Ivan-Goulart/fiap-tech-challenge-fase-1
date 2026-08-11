package br.com.postech.techchallenge.usuario.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EnderecoJpaEmbeddable {
	@Column(nullable = false, length = 120) private String rua;
	@Column(nullable = false, length = 20) private String numero;
	@Column(length = 80) private String complemento;
	@Column(nullable = false, length = 80) private String bairro;
	@Column(nullable = false, length = 80) private String cidade;
	@Column(nullable = false, length = 2) private String estado;
	@Column(nullable = false, length = 8) private String cep;

	protected EnderecoJpaEmbeddable() { }

	public EnderecoJpaEmbeddable(String rua, String numero, String complemento, String bairro,
			String cidade, String estado, String cep) {
		this.rua = rua;
		this.numero = numero;
		this.complemento = complemento;
		this.bairro = bairro;
		this.cidade = cidade;
		this.estado = estado;
		this.cep = cep;
	}

	public String getRua() { return rua; }
	public String getNumero() { return numero; }
	public String getComplemento() { return complemento; }
	public String getBairro() { return bairro; }
	public String getCidade() { return cidade; }
	public String getEstado() { return estado; }
	public String getCep() { return cep; }
}
