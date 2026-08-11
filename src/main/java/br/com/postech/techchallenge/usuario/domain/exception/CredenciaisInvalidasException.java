package br.com.postech.techchallenge.usuario.domain.exception;

public class CredenciaisInvalidasException extends RuntimeException {
	public CredenciaisInvalidasException() { super("Login ou senha inválidos."); }
}
