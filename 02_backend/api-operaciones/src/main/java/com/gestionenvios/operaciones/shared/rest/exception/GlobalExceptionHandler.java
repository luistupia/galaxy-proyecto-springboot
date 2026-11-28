package com.gestionenvios.operaciones.shared.rest.exception;

import java.util.List;
import java.util.Objects;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALOR_INVALIDO = "Valor inválido";

    record ErrorValidacion(String campo, String mensaje) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail datosInvalidos(MethodArgumentNotValidException ex) {
        var errores = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErrorValidacion(e.getField(), mensaje(e.getDefaultMessage())))
                .toList();

        return badRequest("Datos inválidos", "Revisa los campos enviados", errores);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail parametrosInvalidos(HandlerMethodValidationException ex) {
        var errores = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> new ErrorValidacion(
                                nombreParametro(r.getMethodParameter()),
                                mensaje(e.getDefaultMessage()))))
                .toList();

        return badRequest("Parámetros inválidos", "Revisa los parámetros enviados", errores);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail errorInesperado(Exception ex) {        
        if (ex instanceof ErrorResponse errorResponse) {
            return errorResponse.getBody();
        }
        log.error("Error no controlado", ex);

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
        problema.setTitle("Error interno");
        return problema;
    }

    private static ProblemDetail badRequest(String titulo, String detalle, List<ErrorValidacion> errores) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
        problema.setTitle(titulo);
        problema.setProperty("errores", errores);
        return problema;
    }

    private static String mensaje(String mensaje) {
        return mensaje != null ? mensaje : VALOR_INVALIDO;
    }

    private static String nombreParametro(MethodParameter parametro) {
        RequestParam rp = parametro.getParameterAnnotation(RequestParam.class);
        if (rp != null && !rp.name().isBlank()) {
            return rp.name();
        }
        return Objects.requireNonNullElse(parametro.getParameterName(), "desconocido");
    }
}