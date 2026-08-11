package br.com.postech.techchallenge.security;

import br.com.postech.techchallenge.usuario.application.CodificadorSenha;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptCodificadorSenha implements CodificadorSenha {
	private final PasswordEncoder passwordEncoder;

	public BCryptCodificadorSenha(PasswordEncoder passwordEncoder) { this.passwordEncoder = passwordEncoder; }

	@Override public String codificar(String senhaAberta) { return passwordEncoder.encode(senhaAberta); }
	@Override public boolean corresponde(String senhaAberta, String senhaCodificada) {
		return passwordEncoder.matches(senhaAberta, senhaCodificada);
	}
}
