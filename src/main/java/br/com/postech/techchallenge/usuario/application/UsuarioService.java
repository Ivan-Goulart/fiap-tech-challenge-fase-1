package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.exception.EmailJaCadastradoException;
import br.com.postech.techchallenge.usuario.domain.exception.LoginJaCadastradoException;
import br.com.postech.techchallenge.usuario.domain.exception.SenhaAtualInvalidaException;
import br.com.postech.techchallenge.usuario.domain.exception.UsuarioNaoEncontradoException;
import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

public class UsuarioService implements UsuarioUseCase {

	private final UsuarioRepository repository;
	private final CodificadorSenha codificadorSenha;
	private final Clock clock;

	public UsuarioService(UsuarioRepository repository, CodificadorSenha codificadorSenha, Clock clock) {
		this.repository = repository;
		this.codificadorSenha = codificadorSenha;
		this.clock = clock;
	}

	@Override
	public Usuario criar(CriarUsuarioCommand command) {
		var email = normalizarMinusculo(command.email());
		var login = normalizarMinusculo(command.login());
		garantirEmailDisponivel(email);
		garantirLoginDisponivel(login);
		var usuario = Usuario.novo(normalizarTexto(command.nome()), email, login,
				codificadorSenha.codificar(command.senha()), command.tipoUsuario(),
				normalizarEndereco(command.endereco()), agora());
		return repository.salvar(usuario);
	}

	@Override
	public Usuario buscarPorId(Long id) {
		return repository.buscarPorId(id).orElseThrow(() -> new UsuarioNaoEncontradoException(id));
	}

	@Override
	public List<Usuario> buscarPorNome(String nome) {
		return repository.buscarPorNome(nome == null ? "" : nome.trim());
	}

	@Override
	public Usuario atualizar(Long id, AtualizarUsuarioCommand command) {
		var usuario = buscarPorId(id);
		var email = normalizarMinusculo(command.email());
		var login = normalizarMinusculo(command.login());
		if (!usuario.getEmail().equals(email)) garantirEmailDisponivel(email);
		if (!usuario.getLogin().equals(login)) garantirLoginDisponivel(login);
		usuario.atualizarDados(normalizarTexto(command.nome()), email, login, command.tipoUsuario(),
				normalizarEndereco(command.endereco()), agora());
		return repository.salvar(usuario);
	}

	@Override
	public void alterarSenha(Long id, String senhaAtual, String novaSenha) {
		var usuario = buscarPorId(id);
		if (!codificadorSenha.corresponde(senhaAtual, usuario.getSenhaHash())) {
			throw new SenhaAtualInvalidaException();
		}
		usuario.alterarSenha(codificadorSenha.codificar(novaSenha), agora());
		repository.salvar(usuario);
	}

	@Override
	public void excluir(Long id) {
		repository.excluir(buscarPorId(id));
	}

	private void garantirEmailDisponivel(String email) {
		if (repository.existePorEmail(email)) throw new EmailJaCadastradoException();
	}

	private void garantirLoginDisponivel(String login) {
		if (repository.existePorLogin(login)) throw new LoginJaCadastradoException();
	}

	private Instant agora() { return clock.instant(); }

	private static String normalizarMinusculo(String valor) {
		return valor.trim().toLowerCase(Locale.ROOT);
	}

	private static String normalizarTexto(String valor) {
		return valor.trim().replaceAll("\\s+", " ");
	}

	private static Endereco normalizarEndereco(Endereco endereco) {
		return new Endereco(normalizarTexto(endereco.rua()), endereco.numero().trim(),
				endereco.complemento() == null || endereco.complemento().isBlank()
						? null : normalizarTexto(endereco.complemento()),
				normalizarTexto(endereco.bairro()), normalizarTexto(endereco.cidade()),
				endereco.estado().trim().toUpperCase(Locale.ROOT), endereco.cep().replaceAll("\\D", ""));
	}
}
