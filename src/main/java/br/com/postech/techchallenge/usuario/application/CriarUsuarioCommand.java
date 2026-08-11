package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;

public record CriarUsuarioCommand(
		String nome, String email, String login, String senha,
		TipoUsuario tipoUsuario, Endereco endereco
) {
}
