package com.gestionenvios.operaciones.envios.infrastructure.rest.exception;

import com.gestionenvios.operaciones.envios.domain.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class EnvioExceptionHandler {

    @ExceptionHandler(EnvioNoEncontradoException.class)
    public ProblemDetail envioNoEncontrado(
            EnvioNoEncontradoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());

        problema.setTitle("Envío no encontrado");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(EnvioNoAdmitePaquetesException.class)
    public ProblemDetail envioNoAdmitePaquetes(
            EnvioNoAdmitePaquetesException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("El envío no admite paquetes");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler({
            EnvioSinContenidoException.class,
            RegistroEnvioInvalidoException.class
    })
    public ProblemDetail registroEnvioInvalido(
            RuntimeException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage());

        problema.setTitle("Registro de envío inválido");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(EnvioNoEditableException.class)
    public ProblemDetail envioNoEditable(
            EnvioNoEditableException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("Envío no editable");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(EnvioNoDisponibleParaDespachoException.class)
    public ProblemDetail envioNoDisponibleParaDespacho(
            EnvioNoDisponibleParaDespachoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("Envío no disponible para despacho");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(RetiroEnvioDespachoInvalidoException.class)
    public ProblemDetail retiroEnvioInvalido(
            RetiroEnvioDespachoInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("No se puede retirar el envío");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(EstadoEnvioInvalidoException.class)
    public ProblemDetail estadoEnvioInvalido(
            EstadoEnvioInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("Estado del envío inválido");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }
}