package br.com.postech.techchallenge.usuario.application;

import java.time.Instant;

public record TokenGerado(String tokenAcesso, Instant expiraEm) {
}
