package br.com.postech.techchallenge.usuario.api.dto;

import br.com.postech.techchallenge.usuario.application.ResultadoAutenticacao;

import java.time.Instant;

public record LoginResponse(
		String tipoToken, String tokenAcesso, Instant expiraEm, UsuarioResponse usuario
) {
	public static LoginResponse de(ResultadoAutenticacao resultado) {
		return new LoginResponse("Bearer", resultado.token().tokenAcesso(), resultado.token().expiraEm(),
				UsuarioResponse.de(resultado.usuario()));
	}
}
