package com.gestionenvios.operaciones.despacho.infrastructure.rest.exception;

import com.gestionenvios.operaciones.despacho.domain.exception.CierreManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.InicioRepartoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.ManifiestoNoEncontradoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RegistroEntregaInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RegistroManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RetiroManifiestoInvalidoException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class DespachoExceptionHandler {

    @ExceptionHandler(ManifiestoNoEncontradoException.class)
    public ProblemDetail manifiestoNoEncontrado(
            ManifiestoNoEncontradoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());

        problema.setTitle("Manifiesto no encontrado");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(RegistroManifiestoInvalidoException.class)
    public ProblemDetail registroManifiestoInvalido(
            RegistroManifiestoInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage());

        problema.setTitle("Registro de manifiesto inválido");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(RetiroManifiestoInvalidoException.class)
    public ProblemDetail retiroManifiestoInvalido(
            RetiroManifiestoInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("No se puede retirar el envío");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(InicioRepartoInvalidoException.class)
    public ProblemDetail inicioRepartoInvalido(
            InicioRepartoInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("No se puede iniciar el reparto");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(RegistroEntregaInvalidoException.class)
    public ProblemDetail registroEntregaInvalido(
            RegistroEntregaInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("No se puede registrar la entrega");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }

    @ExceptionHandler(CierreManifiestoInvalidoException.class)
    public ProblemDetail cierreManifiestoInvalido(
            CierreManifiestoInvalidoException exception,
            HttpServletRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());

        problema.setTitle("No se puede cerrar el manifiesto");
        problema.setInstance(URI.create(request.getRequestURI()));

        return problema;
    }
}