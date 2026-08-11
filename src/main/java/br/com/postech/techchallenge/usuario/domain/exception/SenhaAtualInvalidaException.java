package br.com.postech.techchallenge.usuario.domain.exception;

public class SenhaAtualInvalidaException extends RuntimeException {
	public SenhaAtualInvalidaException() { super("A senha atual é inválida."); }
}
