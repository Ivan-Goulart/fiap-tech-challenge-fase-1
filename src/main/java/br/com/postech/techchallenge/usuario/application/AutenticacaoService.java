package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.exception.CredenciaisInvalidasException;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;

import java.util.Locale;

public class AutenticacaoService implements AutenticacaoUseCase {

	private final UsuarioRepository repository;
	private final CodificadorSenha codificadorSenha;
	private final ProvedorToken provedorToken;

	public AutenticacaoService(UsuarioRepository repository, CodificadorSenha codificadorSenha,
			ProvedorToken provedorToken) {
		this.repository = repository;
		this.codificadorSenha = codificadorSenha;
		this.provedorToken = provedorToken;
	}

	@Override
	public ResultadoAutenticacao autenticar(String login, String senha) {
		var usuario = repository.buscarPorLogin(login.trim().toLowerCase(Locale.ROOT))
				.orElseThrow(CredenciaisInvalidasException::new);
		if (!codificadorSenha.corresponde(senha, usuario.getSenhaHash())) {
			throw new CredenciaisInvalidasException();
		}
		return new ResultadoAutenticacao(usuario, provedorToken.gerar(usuario));
	}
}
