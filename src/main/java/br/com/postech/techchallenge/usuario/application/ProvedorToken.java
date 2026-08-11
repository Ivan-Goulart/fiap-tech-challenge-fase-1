package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.model.Usuario;

public interface ProvedorToken {
	TokenGerado gerar(Usuario usuario);
}
