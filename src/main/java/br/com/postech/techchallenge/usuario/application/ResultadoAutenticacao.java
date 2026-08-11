package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.model.Usuario;

public record ResultadoAutenticacao(Usuario usuario, TokenGerado token) {
}
