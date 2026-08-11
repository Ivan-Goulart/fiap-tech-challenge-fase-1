package br.com.postech.techchallenge.usuario.infrastructure.persistence;

import br.com.postech.techchallenge.usuario.domain.model.Endereco;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;

final class UsuarioPersistenceMapper {
	private UsuarioPersistenceMapper() { }

	static UsuarioJpaEntity paraEntidade(Usuario usuario) {
		var endereco = usuario.getEndereco();
		return new UsuarioJpaEntity(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getLogin(),
				usuario.getSenhaHash(), usuario.getTipoUsuario(),
				new EnderecoJpaEmbeddable(endereco.rua(), endereco.numero(), endereco.complemento(),
						endereco.bairro(), endereco.cidade(), endereco.estado(), endereco.cep()),
				usuario.getDataUltimaAlteracao(), usuario.getVersao());
	}

	static Usuario paraDominio(UsuarioJpaEntity entidade) {
		var endereco = entidade.getEndereco();
		return new Usuario(entidade.getId(), entidade.getNome(), entidade.getEmail(), entidade.getLogin(),
				entidade.getSenhaHash(), entidade.getTipoUsuario(),
				new Endereco(endereco.getRua(), endereco.getNumero(), endereco.getComplemento(),
						endereco.getBairro(), endereco.getCidade(), endereco.getEstado(), endereco.getCep()),
				entidade.getDataUltimaAlteracao(), entidade.getVersao());
	}
}
