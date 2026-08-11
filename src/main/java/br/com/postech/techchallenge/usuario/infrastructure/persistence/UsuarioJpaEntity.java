package br.com.postech.techchallenge.usuario.infrastructure.persistence;

import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
@Table(name = "usuarios")
public class UsuarioJpaEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 120) private String nome;
	@Column(nullable = false, unique = true, length = 180) private String email;
	@Column(nullable = false, unique = true, length = 80) private String login;
	@Column(name = "senha_hash", nullable = false, length = 100) private String senhaHash;
	@Enumerated(EnumType.STRING)
	@Column(name = "tipo_usuario", nullable = false, length = 30) private TipoUsuario tipoUsuario;
	@Embedded private EnderecoJpaEmbeddable endereco;
	@Column(name = "data_ultima_alteracao", nullable = false) private Instant dataUltimaAlteracao;
	@Version @Column(nullable = false) private Long versao;

	protected UsuarioJpaEntity() { }

	public UsuarioJpaEntity(Long id, String nome, String email, String login, String senhaHash,
			TipoUsuario tipoUsuario, EnderecoJpaEmbeddable endereco, Instant dataUltimaAlteracao, Long versao) {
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

	public Long getId() { return id; }
	public String getNome() { return nome; }
	public String getEmail() { return email; }
	public String getLogin() { return login; }
	public String getSenhaHash() { return senhaHash; }
	public TipoUsuario getTipoUsuario() { return tipoUsuario; }
	public EnderecoJpaEmbeddable getEndereco() { return endereco; }
	public Instant getDataUltimaAlteracao() { return dataUltimaAlteracao; }
	public Long getVersao() { return versao; }
}
