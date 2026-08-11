package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.exception.CredenciaisInvalidasException;
import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {
	@Mock UsuarioRepository repository;
	@Mock CodificadorSenha codificadorSenha;
	@Mock ProvedorToken provedorToken;
	private AutenticacaoService service;

	@BeforeEach void setUp() { service = new AutenticacaoService(repository, codificadorSenha, provedorToken); }

	@Test
	void deveAutenticarCredenciaisValidas() {
		var usuario = usuario();
		var expiraEm = Instant.now().plusSeconds(600);
		when(repository.buscarPorLogin("maria")).thenReturn(Optional.of(usuario));
		when(codificadorSenha.corresponde("Senha@123", "hash")).thenReturn(true);
		when(provedorToken.gerar(usuario)).thenReturn(new TokenGerado("jwt-token", expiraEm));
		var resultado = service.autenticar(" Maria ", "Senha@123");
		assertThat(resultado.token().tokenAcesso()).isEqualTo("jwt-token");
		assertThat(resultado.usuario()).isSameAs(usuario);
	}

	@Test
	void deveRejeitarLoginDesconhecido() {
		when(repository.buscarPorLogin("inexistente")).thenReturn(Optional.empty());
		assertThatThrownBy(() -> service.autenticar("inexistente", "senha"))
				.isInstanceOf(CredenciaisInvalidasException.class);
	}

	private static Usuario usuario() {
		return new Usuario(1L, "Maria", "maria@email.com", "maria", "hash", TipoUsuario.CLIENTE,
				new Endereco("Rua A", "1", null, "Centro", "São Paulo", "SP", "01001000"),
				Instant.now(), 0L);
	}
}
