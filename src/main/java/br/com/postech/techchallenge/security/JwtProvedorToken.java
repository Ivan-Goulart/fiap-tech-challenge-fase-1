package br.com.postech.techchallenge.security;

import br.com.postech.techchallenge.usuario.application.ProvedorToken;
import br.com.postech.techchallenge.usuario.application.TokenGerado;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class JwtProvedorToken implements ProvedorToken {
	private final JwtEncoder jwtEncoder;
	private final JwtProperties properties;

	public JwtProvedorToken(JwtEncoder jwtEncoder, JwtProperties properties) {
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	@Override
	public TokenGerado gerar(Usuario usuario) {
		var emitidoEm = Instant.now();
		var expiraEm = emitidoEm.plus(properties.expiration());
		var claims = JwtClaimsSet.builder()
				.issuer(properties.issuer()).issuedAt(emitidoEm).expiresAt(expiraEm)
				.subject(usuario.getId().toString())
				.claim("login", usuario.getLogin())
				.claim("nome", usuario.getNome())
				.claim("roles", List.of("ROLE_" + usuario.getTipoUsuario().name()))
				.build();
		var header = JwsHeader.with(MacAlgorithm.HS256).build();
		var token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenGerado(token, expiraEm);
	}
}
