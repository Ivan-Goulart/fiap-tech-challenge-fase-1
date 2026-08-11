package br.com.postech.techchallenge.usuario.application;

public interface CodificadorSenha {
	String codificar(String senhaAberta);
	boolean corresponde(String senhaAberta, String senhaCodificada);
}
