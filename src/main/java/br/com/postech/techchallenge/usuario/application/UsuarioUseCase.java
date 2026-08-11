package br.com.postech.techchallenge.usuario.application;

import br.com.postech.techchallenge.usuario.domain.model.Usuario;

import java.util.List;

public interface UsuarioUseCase {
	Usuario criar(CriarUsuarioCommand command);
	Usuario buscarPorId(Long id);
	List<Usuario> buscarPorNome(String nome);
	Usuario atualizar(Long id, AtualizarUsuarioCommand command);
	void alterarSenha(Long id, String senhaAtual, String novaSenha);
	void excluir(Long id);
}
