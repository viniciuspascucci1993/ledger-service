package com.viniciuspascucci.ledger.adapters.in.web;

import com.viniciuspascucci.ledger.application.exception.ChaveIdempotenciaConflitoException;
import com.viniciuspascucci.ledger.application.exception.LancamentoNaoEncontradoException;
import com.viniciuspascucci.ledger.domain.EstornoNaoPermitidoException;
import com.viniciuspascucci.ledger.domain.LancamentoDesequilibradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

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
}
