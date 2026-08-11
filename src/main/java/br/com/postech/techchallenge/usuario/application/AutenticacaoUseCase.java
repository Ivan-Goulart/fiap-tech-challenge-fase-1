package br.com.postech.techchallenge.usuario.application;

public interface AutenticacaoUseCase {
	ResultadoAutenticacao autenticar(String login, String senha);
}
