package com.gestionenvios.operaciones.empleados.infrastructure.rest.exception;

import com.gestionenvios.operaciones.empleados.domain.exception.EmpleadoNoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class EmpleadoExceptionHandler {

    @ExceptionHandler(EmpleadoNoEncontradoException.class)
    public ProblemDetail empleadoNoEncontrado(
            EmpleadoNoEncontradoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problema.setTitle("Empleado no encontrado");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }
}