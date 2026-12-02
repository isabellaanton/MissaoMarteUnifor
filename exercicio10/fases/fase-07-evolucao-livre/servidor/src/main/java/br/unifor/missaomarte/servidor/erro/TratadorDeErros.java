package br.unifor.missaomarte.servidor.erro;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorDeErros {
    @ExceptionHandler(NomeJaExisteException.class)
    ResponseEntity<ProblemDetail> nomeDuplicado(NomeJaExisteException erro) {
        return problema(HttpStatus.CONFLICT, "Nome já cadastrado", erro.getMessage());
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    ResponseEntity<ProblemDetail> credenciaisInvalidas(CredenciaisInvalidasException erro) {
        return problema(HttpStatus.UNAUTHORIZED, "Autenticação inválida", erro.getMessage());
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    ResponseEntity<ProblemDetail> usuarioNaoEncontrado(UsuarioNaoEncontradoException erro) {
        return problema(HttpStatus.NOT_FOUND, "Conta não encontrada", erro.getMessage());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    ResponseEntity<ProblemDetail> acessoNegado() {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado", "Você não tem permissão para este recurso.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> argumentoInvalido(IllegalArgumentException erro) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", erro.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validacao(MethodArgumentNotValidException erro) {
        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Confira os campos enviados.");
        detalhe.setTitle("Dados inválidos");
        detalhe.setType(URI.create("https://missao-marte.invalid/erros/validacao"));
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError campo : erro.getBindingResult().getFieldErrors()) campos.putIfAbsent(campo.getField(), "Valor ausente ou fora do formato permitido.");
        detalhe.setProperty("campos", campos);
        return ResponseEntity.badRequest().body(detalhe);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> corpoInvalido() {
        return problema(HttpStatus.BAD_REQUEST, "Corpo inválido", "O corpo da requisição está ausente ou tem formato inválido.");
    }

    private ResponseEntity<ProblemDetail> problema(HttpStatus status, String titulo, String mensagem) {
        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(status, mensagem);
        detalhe.setTitle(titulo);
        detalhe.setType(URI.create("https://missao-marte.invalid/erros/" + status.value()));
        return ResponseEntity.status(status).body(detalhe);
    }
}
