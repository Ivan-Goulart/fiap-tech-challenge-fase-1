package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;

public record AtualizarUsuarioCommand(
		String nome, String email, String login,
		TipoUsuario tipoUsuario, Endereco endereco
) {
}
