package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.LancamentoDesequilibradoException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(LancamentoDesequilibradoException.class)
    ProblemDetail lancamentoDesequilibrado(LancamentoDesequilibradoException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), ex.getMessage());
        problemDetail.setTitle("Lançamento desequilibrado");
        return problemDetail;
    }

    @ExceptionHandler(LancamentoNaoEncontradoException.class)
    ProblemDetail lancamentoNaoEncontrado(LancamentoNaoEncontradoException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(404), ex.getMessage());
        problemDetail.setTitle("Lançamento não encontrado");
        return problemDetail;
    }

    @ExceptionHandler(ChaveIdempotenciaConflitoException.class)
    ProblemDetail idempotencyKeyUtilizada(ChaveIdempotenciaConflitoException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), ex.getMessage());
        problemDetail.setTitle("Idempotency-Key já utilizada");
        return problemDetail;
    }

    @ExceptionHandler(CursorInvalidoException.class)
    ProblemDetail handleCursorInvalido(CursorInvalidoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(400), ex.getMessage());
        problem.setTitle("Cursor inválido");
        return problem;
    }

    @ExceptionHandler(EstornoNaoPermitidoException.class)
    ProblemDetail handleEstornoNaoPermitido(EstornoNaoPermitidoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), ex.getMessage());
        problem.setTitle("Estorno não permitido");
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatusCode statusCode,
                                                        WebRequest request) {
        String detail = "O parâmetro '" + ex.getPropertyName() + "' deve ser um "
                + Objects.requireNonNull(ex.getRequiredType()).getSimpleName() + " válido";

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statusCode, detail);
        problem.setTitle("Parâmetro inválido");
        return handleExceptionInternal(ex, problem, headers, statusCode, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode statusCode,
                                                                            WebRequest request) {
        String detail = ex.getParameterValidationResults().stream()
                .flatMap(resultado -> resultado.getResolvableErrors().stream()
                        .map(erro -> resultado.getMethodParameter().getParameterName()
                + ": " + erro.getDefaultMessage()))
                .collect(Collectors.joining("; "));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statusCode, detail);
        problem.setTitle("Parâmetro inválido");
        return handleExceptionInternal(ex, problem, headers, statusCode, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode statusCode,
                                                                  WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statusCode,
                "O corpo da requisição está malformado ou tem um campo com tipo inválido");
        problem.setTitle("Corpo da requisição inválido");
        return handleExceptionInternal(ex, problem, headers, statusCode, request);
    }
}
