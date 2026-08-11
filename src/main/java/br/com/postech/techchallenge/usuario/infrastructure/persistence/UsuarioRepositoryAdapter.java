package br.com.postech.techchallenge.usuario.infrastructure.persistence;

import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import br.com.postech.techchallenge.usuario.domain.repository.UsuarioRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepository {
	private final SpringDataUsuarioRepository repository;

	public UsuarioRepositoryAdapter(SpringDataUsuarioRepository repository) { this.repository = repository; }

	@Override public Usuario salvar(Usuario usuario) {
		return UsuarioPersistenceMapper.paraDominio(repository.save(UsuarioPersistenceMapper.paraEntidade(usuario)));
	}
	@Override public Optional<Usuario> buscarPorId(Long id) {
		return repository.findById(id).map(UsuarioPersistenceMapper::paraDominio);
	}
	@Override public Optional<Usuario> buscarPorLogin(String login) {
		return repository.findByLoginIgnoreCase(login).map(UsuarioPersistenceMapper::paraDominio);
	}
	@Override public boolean existePorEmail(String email) { return repository.existsByEmailIgnoreCase(email); }
	@Override public boolean existePorLogin(String login) { return repository.existsByLoginIgnoreCase(login); }
	@Override public List<Usuario> buscarPorNome(String nome) {
		return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome).stream()
				.map(UsuarioPersistenceMapper::paraDominio).toList();
	}
	@Override public void excluir(Usuario usuario) { repository.deleteById(usuario.getId()); }
}
