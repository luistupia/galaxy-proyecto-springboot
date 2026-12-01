package com.gestionenvios.operaciones.envios.application.service;

import com.gestionenvios.operaciones.envios.application.model.EnvioDetalle;
import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.application.port.in.EnvioUseCase;
import com.gestionenvios.operaciones.envios.application.port.out.*;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoAdmitePaquetesException;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoEditableException;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoEncontradoException;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioSinContenidoException;
import com.gestionenvios.operaciones.envios.domain.exception.RegistroEnvioInvalidoException;
import com.gestionenvios.operaciones.envios.domain.exception.RetiroEnvioDespachoInvalidoException;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.shared.model.Pagina;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnvioService implements EnvioUseCase {

    private final EnvioRepositoryPort envioRepositoryPort;
    private final PaqueteRepositoryPort paqueteRepositoryPort;
    private final MovimientoEnvioRepositoryPort movimientoEnvioRepositoryPort;
    private final ConsultarClienteEnvioPort consultarClienteEnvioPort;
    private final ConsultarOperadorEnvioPort consultarOperadorEnvioPort;

    @Override
    @Transactional
    public EnvioDetalle registrarEnvio(
            Envio envio,
            List<Paquete> paquetes) {

        if (!consultarClienteEnvioPort.existeClienteActivo(envio.getClienteId())) {
            throw RegistroEnvioInvalidoException.clienteNoDisponible();
        }

        if (!consultarOperadorEnvioPort.existeOperadorActivo(
                envio.getRegistradoPor())) {
            throw RegistroEnvioInvalidoException.operadorNoValido();
        }

        List<Paquete> paquetesRecibidos = paquetes == null
                ? List.of()
                : paquetes;

        boolean tieneContenido = envio.getContenido() != null
                && !envio.getContenido().isBlank();

        if (!tieneContenido && paquetesRecibidos.isEmpty()) {
            throw new EnvioSinContenidoException();
        }

        Envio nuevoEnvio = Envio.registrar(
                envio.getClienteId(),
                envio.getNombreRemitente(),
                envio.getContenido(),
                envio.getNombreDestinatario(),
                envio.getTelefonoDestinatario(),
                envio.getDireccionEntrega(),
                envio.getReferenciaEntrega(),
                envio.getCiudadEntrega(),
                envio.getRegistradoPor());

        Envio guardado = envioRepositoryPort.guardarEnvio(nuevoEnvio);

        List<Paquete> paquetesDelEnvio = paquetesRecibidos.stream()
                .map(paquete -> Paquete.registrar(
                        guardado.getId(),
                        paquete.getDescripcion(),
                        paquete.getPesoKg()))
                .toList();

        List<Paquete> paquetesGuardados = paquetesDelEnvio.isEmpty()
                ? List.of()
                : paqueteRepositoryPort.guardarPaquetes(paquetesDelEnvio);

        MovimientoEnvio ingreso = MovimientoEnvio.registrarIngreso(
                guardado.getId(),
                guardado.getRegistradoPor());

        movimientoEnvioRepositoryPort.guardarMovimiento(ingreso);

        return new EnvioDetalle(guardado, paquetesGuardados);
    }

    @Override
    @Transactional(readOnly = true)
    public EnvioDetalle buscarEnvioPorCodigoSeguimiento(
            String codigoSeguimiento,
            boolean incluirPaquetes) {

        Envio envio = envioRepositoryPort
                .buscarEnvioPorCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(
                        () -> EnvioNoEncontradoException
                                .porCodigoSeguimiento(codigoSeguimiento));

        List<Paquete> paquetes = incluirPaquetes
                ? paqueteRepositoryPort.listarPaquetesPorEnvioId(envio.getId())
                : null;

        return new EnvioDetalle(envio, paquetes);
    }

    @Override
    @Transactional
    public List<Paquete> agregarPaquetes(
            String codigoSeguimiento,
            List<Paquete> paquetes) {

        Envio envio = envioRepositoryPort
                .buscarEnvioPorCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(() -> EnvioNoEncontradoException
                        .porCodigoSeguimiento(codigoSeguimiento));

        if (envio.getEstado() != EstadoEnvio.INGRESADO) {
            throw new EnvioNoAdmitePaquetesException(codigoSeguimiento);
        }

        var nuevosPaquetes = paquetes.stream()
                .map(paquete -> Paquete.registrar(
                        envio.getId(),
                        paquete.getDescripcion(),
                        paquete.getPesoKg()))
                .toList();

        return paqueteRepositoryPort.guardarPaquetes(nuevosPaquetes);
    }

    @Override
    @Transactional
    public EnvioDetalle actualizarDestinatario(
            String codigoSeguimiento,
            Envio datosDestinatario) {

        Envio actual = envioRepositoryPort
                .buscarEnvioPorCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(() -> EnvioNoEncontradoException
                        .porCodigoSeguimiento(codigoSeguimiento));

        if (actual.getEstado() != EstadoEnvio.INGRESADO) {
            throw new EnvioNoEditableException();
        }

        Envio actualizado = actual.conDatos(
                datosDestinatario.getNombreDestinatario(),
                datosDestinatario.getTelefonoDestinatario(),
                datosDestinatario.getDireccionEntrega(),
                datosDestinatario.getCiudadEntrega(),
                datosDestinatario.getReferenciaEntrega());

        Envio guardado = envioRepositoryPort.guardarEnvio(actualizado);

        return new EnvioDetalle(guardado, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<EnvioListado> listarEnvios(
            String filtro,
            EstadoEnvio estado,
            String ciudadEntrega,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina) {

        return envioRepositoryPort.listarEnvios(
                filtro,
                estado,
                ciudadEntrega,
                fechaDesde,
                fechaHasta,
                numeroPagina,
                tamanioPagina);
    }

    @Override
    @Transactional
    public void asignarEnviosAManifiesto(
            UUID manifiestoId,
            List<String> codigosSeguimiento,
            UUID registradoPor) {

        if (!consultarOperadorEnvioPort.existeOperadorActivo(registradoPor)) {
            throw RegistroEnvioInvalidoException.operadorNoValido();
        }

        var codigos = codigosSeguimiento.stream()
                .distinct()
                .sorted()
                .toList();

        for (String codigo : codigos) {
            Envio envio = envioRepositoryPort
                    .buscarEnvioPorCodigoParaActualizar(codigo)
                    .orElseThrow(
                            () -> EnvioNoEncontradoException
                                    .porCodigoSeguimiento(codigo));

            Envio asignado = envio.asignarARepartidor();
            envioRepositoryPort.guardarEnvio(asignado);

            MovimientoEnvio movimiento = MovimientoEnvio.registrarAsignacion(
                    envio.getId(),
                    manifiestoId,
                    registradoPor);

            movimientoEnvioRepositoryPort.guardarMovimiento(movimiento);
        }
    }

    @Override
    @Transactional
    public void retirarEnvioDelManifiestoDespacho(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID registradoPor) {

        if (!consultarOperadorEnvioPort.existeOperadorActivo(registradoPor)) {
            throw RegistroEnvioInvalidoException.operadorNoValido();
        }

        Envio envio = envioRepositoryPort
                .buscarEnvioPorCodigoParaActualizar(codigoSeguimiento)
                .orElseThrow(
                        () -> EnvioNoEncontradoException
                                .porCodigoSeguimiento(codigoSeguimiento));

        if (!movimientoEnvioRepositoryPort.envioEstaEnManifiesto(
                envio.getId(), manifiestoId)) {
            throw new RetiroEnvioDespachoInvalidoException(
                    codigoSeguimiento,
                    manifiestoId);
        }

        Envio envioRetiradoEnvio = envio.retirarDelManifiestoDespacho();

        movimientoEnvioRepositoryPort.eliminarAsignacion(
                envio.getId(),
                manifiestoId);

        envioRepositoryPort.guardarEnvio(envioRetiradoEnvio);
    }
}