package br.com.postech.techchallenge.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(String issuer, String secret, Duration expiration) {
	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalArgumentException("security.jwt.secret deve possuir pelo menos 32 bytes");
		}
	}
}
