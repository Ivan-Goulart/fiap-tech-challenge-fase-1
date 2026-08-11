package br.com.postech.techchallenge.usuario.domain.exception;

public class UsuarioNaoEncontradoException extends RuntimeException {
	public UsuarioNaoEncontradoException(Long id) {
		super("Usuário não encontrado: " + id);
	}
}
