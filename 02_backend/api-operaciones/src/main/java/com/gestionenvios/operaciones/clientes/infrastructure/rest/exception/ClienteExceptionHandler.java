package com.gestionenvios.operaciones.clientes.infrastructure.rest.exception;

import com.gestionenvios.operaciones.clientes.domain.exception.ClienteNoEncontradoException;
import com.gestionenvios.operaciones.clientes.domain.exception.ClienteRegistradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.net.URI;

@RestControllerAdvice
public class ClienteExceptionHandler {

    @ExceptionHandler(ClienteRegistradoException.class)
    public ProblemDetail clienteRegistrado(
            ClienteRegistradoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        problema.setType(URI.create("about:blank"));
        problema.setTitle("Cliente ya registrado");
        //problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(ClienteNoEncontradoException.class)
    public ProblemDetail clienteNoEncontrado(
            ClienteNoEncontradoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problema.setType(URI.create("about:blank"));
        problema.setTitle("Cliente no encontrado");
        //problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }
}