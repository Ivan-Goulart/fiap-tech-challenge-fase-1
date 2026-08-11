package br.com.postech.techchallenge.usuario.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataUsuarioRepository extends JpaRepository<UsuarioJpaEntity, Long> {
	Optional<UsuarioJpaEntity> findByLoginIgnoreCase(String login);
	boolean existsByEmailIgnoreCase(String email);
	boolean existsByLoginIgnoreCase(String login);
	List<UsuarioJpaEntity> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
}
