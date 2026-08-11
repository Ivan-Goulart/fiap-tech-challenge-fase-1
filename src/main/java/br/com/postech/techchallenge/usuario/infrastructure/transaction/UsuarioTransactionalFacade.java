package br.com.postech.techchallenge.usuario.infrastructure.transaction;

import br.com.postech.techchallenge.usuario.application.AtualizarUsuarioCommand;
import br.com.postech.techchallenge.usuario.application.CriarUsuarioCommand;
import br.com.postech.techchallenge.usuario.application.UsuarioService;
import br.com.postech.techchallenge.usuario.application.UsuarioUseCase;
import br.com.postech.techchallenge.usuario.domain.model.Usuario;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Primary
@Component
public class UsuarioTransactionalFacade implements UsuarioUseCase {
	private final UsuarioService service;

	public UsuarioTransactionalFacade(UsuarioService service) { this.service = service; }

	@Override @Transactional public Usuario criar(CriarUsuarioCommand command) { return service.criar(command); }
	@Override @Transactional(readOnly = true) public Usuario buscarPorId(Long id) { return service.buscarPorId(id); }
	@Override @Transactional(readOnly = true) public List<Usuario> buscarPorNome(String nome) { return service.buscarPorNome(nome); }
	@Override @Transactional public Usuario atualizar(Long id, AtualizarUsuarioCommand command) { return service.atualizar(id, command); }
	@Override @Transactional public void alterarSenha(Long id, String senhaAtual, String novaSenha) { service.alterarSenha(id, senhaAtual, novaSenha); }
	@Override @Transactional public void excluir(Long id) { service.excluir(id); }
}
