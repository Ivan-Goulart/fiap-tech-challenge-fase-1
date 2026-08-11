package br.com.postech.techchallenge.usuario.domain.exception;

public class EmailJaCadastradoException extends RuntimeException {
	public EmailJaCadastradoException() { super("O e-mail informado já está cadastrado."); }
}
