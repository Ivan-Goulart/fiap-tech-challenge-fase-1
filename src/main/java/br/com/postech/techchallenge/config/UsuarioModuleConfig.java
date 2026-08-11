package br.com.postech.techchallenge.config;

import br.com.postech.techchallenge.usuario.application.AutenticacaoService;
import br.com.postech.techchallenge.usuario.application.AutenticacaoUseCase;
import br.com.postech.techchallenge.usuario.application.CodificadorSenha;
import br.com.postech.techchallenge.usuario.application.ProvedorToken;
import br.com.postech.techchallenge.usuario.application.UsuarioService;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UsuarioModuleConfig {
	@Bean Clock applicationClock() { return Clock.systemUTC(); }

	@Bean
	UsuarioService usuarioService(UsuarioRepository repository, CodificadorSenha codificadorSenha, Clock clock) {
		return new UsuarioService(repository, codificadorSenha, clock);
	}

	@Bean
	AutenticacaoUseCase autenticacaoUseCase(UsuarioRepository repository, CodificadorSenha codificadorSenha,
			ProvedorToken provedorToken) {
		return new AutenticacaoService(repository, codificadorSenha, provedorToken);
	}
}
