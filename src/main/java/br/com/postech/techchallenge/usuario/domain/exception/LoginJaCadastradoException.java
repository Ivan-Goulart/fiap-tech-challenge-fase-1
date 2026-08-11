package br.com.postech.techchallenge.usuario.domain.exception;

public class LoginJaCadastradoException extends RuntimeException {
	public LoginJaCadastradoException() { super("O login informado já está cadastrado."); }
}
