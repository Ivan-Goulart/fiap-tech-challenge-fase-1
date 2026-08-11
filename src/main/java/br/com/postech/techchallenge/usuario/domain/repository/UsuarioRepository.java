package br.com.postech.techchallenge.usuario.domain.repository;

import br.com.postech.techchallenge.usuario.domain.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
	Usuario salvar(Usuario usuario);
	Optional<Usuario> buscarPorId(Long id);
	Optional<Usuario> buscarPorLogin(String login);
	boolean existePorEmail(String email);
	boolean existePorLogin(String login);
	List<Usuario> buscarPorNome(String nome);
	void excluir(Usuario usuario);
}
