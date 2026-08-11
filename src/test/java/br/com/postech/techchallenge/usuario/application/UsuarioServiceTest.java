package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.exception.EmailJaCadastradoException;
import br.com.postech.techchallenge.usuario.domain.exception.SenhaAtualInvalidaException;
import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.TipoUsuario;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
	private static final Instant AGORA = Instant.parse("2026-08-03T12:00:00Z");
	@Mock UsuarioRepository repository;
	@Mock CodificadorSenha codificadorSenha;
	private UsuarioService service;

	@BeforeEach
	void setUp() {
		service = new UsuarioService(repository, codificadorSenha, Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	@Test
	void deveCriarUsuarioNormalizadoComSenhaCodificada() {
		when(codificadorSenha.codificar("Senha@123")).thenReturn("senha-hash");
		when(repository.salvar(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
		var criado = service.criar(new CriarUsuarioCommand("  Maria   Silva ", " MARIA@EMAIL.COM ",
				" Maria.Silva ", "Senha@123", TipoUsuario.CLIENTE, endereco()));
		assertThat(criado.getNome()).isEqualTo("Maria Silva");
		assertThat(criado.getEmail()).isEqualTo("maria@email.com");
		assertThat(criado.getLogin()).isEqualTo("maria.silva");
		assertThat(criado.getSenhaHash()).isEqualTo("senha-hash");
		assertThat(criado.getDataUltimaAlteracao()).isEqualTo(AGORA);
	}

	@Test
	void deveRejeitarEmailDuplicado() {
		when(repository.existePorEmail("maria@email.com")).thenReturn(true);
		assertThatThrownBy(() -> service.criar(new CriarUsuarioCommand("Maria", "maria@email.com",
				"maria", "Senha@123", TipoUsuario.CLIENTE, endereco())))
				.isInstanceOf(EmailJaCadastradoException.class);
		verify(repository, never()).salvar(any());
	}

	@Test
	void deveRejeitarTrocaQuandoSenhaAtualNaoConfere() {
		when(repository.buscarPorId(1L)).thenReturn(Optional.of(usuarioExistente()));
		when(codificadorSenha.corresponde("errada", "hash-atual")).thenReturn(false);
		assertThatThrownBy(() -> service.alterarSenha(1L, "errada", "NovaSenha@456"))
				.isInstanceOf(SenhaAtualInvalidaException.class);
		verify(repository, never()).salvar(any());
	}

	private static Endereco endereco() {
		return new Endereco("Avenida Paulista", "1000", null, "Bela Vista", "São Paulo", "sp", "01310-100");
	}

	private static Usuario usuarioExistente() {
		return new Usuario(1L, "Maria", "maria@email.com", "maria", "hash-atual",
				TipoUsuario.CLIENTE, endereco(), AGORA, 0L);
	}
}
