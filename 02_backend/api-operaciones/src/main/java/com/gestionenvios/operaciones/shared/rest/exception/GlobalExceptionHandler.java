package com.gestionenvios.operaciones.shared.rest.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Revisa los campos enviados"
        );
        problema.setTitle("Datos inválidos");

        var errores = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> Map.of(
                        "campo", error.getField(),
                        "mensaje", Objects.requireNonNullElse(
                                error.getDefaultMessage(),
                                "Valor inválido"
                        )
                ))
                .toList();

        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Revisa los parámetros enviados"
        );
        problema.setTitle("Parámetros inválidos");

        var errores = exception.getParameterValidationResults()
                .stream()
                .flatMap(resultado -> resultado.getResolvableErrors()
                        .stream()
                        .map(error -> Map.of(
                                "parametro", nombreParametro(resultado.getMethodParameter()),
                                "mensaje", Objects.requireNonNullElse(
                                        error.getDefaultMessage(),
                                        "Valor inválido"
                                )
                        )))
                .toList();

       problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail errorInesperado(Exception exception, HttpServletRequest request) {
        log.error("Error no controlado", exception);

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado"
        );
        problema.setTitle("Error interno");
        //problema.setInstance(URI.create(request.getRequestURI()));
        return problema;
    }

    private String nombreParametro(org.springframework.core.MethodParameter parametro) {
        return Optional.ofNullable(parametro.getParameterAnnotation(RequestParam.class))
                .map(RequestParam::name)
                .filter(nombre -> !nombre.isBlank())
                .orElse(Objects.requireNonNullElse(parametro.getParameterName(), "desconocido"));
    }
}