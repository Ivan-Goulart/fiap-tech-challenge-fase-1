package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;

import java.time.Instant;

public record UsuarioResponse(
		Long id, String nome, String email, String login, TipoUsuario tipoUsuario,
		EnderecoResponse endereco, Instant dataUltimaAlteracao
) {
	public static UsuarioResponse de(Usuario usuario) {
		return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getLogin(),
				usuario.getTipoUsuario(), EnderecoResponse.de(usuario.getEndereco()), usuario.getDataUltimaAlteracao());
	}
}
