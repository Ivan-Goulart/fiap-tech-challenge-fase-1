package br.com.postech.techchallenge.usuario.domain.model;

import java.time.Instant;

public class Usuario {

	private final Long id;
	private String nome;
	private String email;
	private String login;
	private String senhaHash;
	private TipoUsuario tipoUsuario;
	private Endereco endereco;
	private Instant dataUltimaAlteracao;
	private Long versao;

	public Usuario(Long id, String nome, String email, String login, String senhaHash,
			TipoUsuario tipoUsuario, Endereco endereco, Instant dataUltimaAlteracao, Long versao) {
		validarDados(nome, email, login, tipoUsuario, endereco);
		exigirTexto(senhaHash, "A senha é obrigatória.");
		if (dataUltimaAlteracao == null) {
			throw new IllegalArgumentException("A data da última alteração é obrigatória.");
		}
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.login = login;
		this.senhaHash = senhaHash;
		this.tipoUsuario = tipoUsuario;
		this.endereco = endereco;
		this.dataUltimaAlteracao = dataUltimaAlteracao;
		this.versao = versao;
	}

	public static Usuario novo(String nome, String email, String login, String senhaHash,
			TipoUsuario tipoUsuario, Endereco endereco, Instant dataCriacao) {
		return new Usuario(null, nome, email, login, senhaHash, tipoUsuario, endereco, dataCriacao, null);
	}

	public void atualizarDados(String nome, String email, String login, TipoUsuario tipoUsuario,
			Endereco endereco, Instant dataAlteracao) {
		validarDados(nome, email, login, tipoUsuario, endereco);
		if (dataAlteracao == null) {
			throw new IllegalArgumentException("A data da alteração é obrigatória.");
		}
		this.nome = nome;
		this.email = email;
		this.login = login;
		this.tipoUsuario = tipoUsuario;
		this.endereco = endereco;
		this.dataUltimaAlteracao = dataAlteracao;
	}

	public void alterarSenha(String novaSenhaHash, Instant dataAlteracao) {
		exigirTexto(novaSenhaHash, "A nova senha é obrigatória.");
		if (dataAlteracao == null) {
			throw new IllegalArgumentException("A data da alteração é obrigatória.");
		}
		this.senhaHash = novaSenhaHash;
		this.dataUltimaAlteracao = dataAlteracao;
	}

	private static void validarDados(String nome, String email, String login, TipoUsuario tipoUsuario,
			Endereco endereco) {
		exigirTexto(nome, "O nome é obrigatório.");
		exigirTexto(email, "O e-mail é obrigatório.");
		exigirTexto(login, "O login é obrigatório.");
		if (tipoUsuario == null) {
			throw new IllegalArgumentException("O tipo de usuário é obrigatório.");
		}
		if (endereco == null) {
			throw new IllegalArgumentException("O endereço é obrigatório.");
		}
	}

	private static void exigirTexto(String valor, String mensagem) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(mensagem);
		}
	}

	public Long getId() { return id; }
	public String getNome() { return nome; }
	public String getEmail() { return email; }
	public String getLogin() { return login; }
	public String getSenhaHash() { return senhaHash; }
	public TipoUsuario getTipoUsuario() { return tipoUsuario; }
	public Endereco getEndereco() { return endereco; }
	public Instant getDataUltimaAlteracao() { return dataUltimaAlteracao; }
	public Long getVersao() { return versao; }
	public void definirVersao(Long versao) { this.versao = versao; }
}
