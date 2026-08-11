package br.com.postech.techchallenge.common.exception;

import br.com.postech.techchallenge.usuario.domain.exception.CredenciaisInvalidasException;
import br.com.postech.techchallenge.usuario.domain.exception.EmailJaCadastradoException;
import br.com.postech.techchallenge.usuario.domain.exception.LoginJaCadastradoException;
import br.com.postech.techchallenge.usuario.domain.exception.SenhaAtualInvalidaException;
import br.com.postech.techchallenge.usuario.domain.exception.UsuarioNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {
	@ExceptionHandler(UsuarioNaoEncontradoException.class)
	ProblemDetail tratarNaoEncontrado(UsuarioNaoEncontradoException exception, HttpServletRequest request) {
		return problema(HttpStatus.NOT_FOUND, "Usuário não encontrado", exception.getMessage(), request);
	}

	@ExceptionHandler({EmailJaCadastradoException.class, LoginJaCadastradoException.class,
			DataIntegrityViolationException.class, ObjectOptimisticLockingFailureException.class})
	ProblemDetail tratarConflito(Exception exception, HttpServletRequest request) {
		var detalhe = exception instanceof DataIntegrityViolationException
				? "Já existe um registro com um dos valores únicos informados."
				: exception instanceof ObjectOptimisticLockingFailureException
						? "O registro foi alterado por outra operação. Recarregue os dados e tente novamente."
						: exception.getMessage();
		return problema(HttpStatus.CONFLICT, "Conflito de dados", detalhe, request);
	}

	@ExceptionHandler({CredenciaisInvalidasException.class, SenhaAtualInvalidaException.class})
	ProblemDetail tratarNaoAutorizado(RuntimeException exception, HttpServletRequest request) {
		return problema(HttpStatus.UNAUTHORIZED, "Credenciais inválidas", exception.getMessage(), request);
	}

	@ExceptionHandler({IllegalArgumentException.class})
	ProblemDetail tratarRegraInvalida(IllegalArgumentException exception, HttpServletRequest request) {
		return problema(HttpStatus.BAD_REQUEST, "Dados inválidos", exception.getMessage(), request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail tratarValidacao(MethodArgumentNotValidException exception, HttpServletRequest request) {
		var errors = new LinkedHashMap<String, String>();
		exception.getBindingResult().getFieldErrors()
				.forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		var problem = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
				"Um ou mais campos não passaram pela validação.", request);
		problem.setProperty("errors", errors);
		return problem;
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
	ProblemDetail tratarRequisicaoInvalida(Exception exception, HttpServletRequest request) {
		return problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
				"O corpo ou algum parâmetro da requisição possui formato inválido.", request);
	}

	static ProblemDetail problema(HttpStatus status, String titulo, String detalhe,
			HttpServletRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(status, detalhe);
		problem.setTitle(titulo);
		problem.setType(URI.create("https://techchallenge.local/problems/" + status.value()));
		problem.setInstance(URI.create(request.getRequestURI()));
		return problem;
	}
}
