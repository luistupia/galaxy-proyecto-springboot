package com.gestionenvios.operaciones.despacho.application.service;

import com.gestionenvios.operaciones.despacho.application.event.EnvioEntregado;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.application.port.in.RepartoUseCase;
import com.gestionenvios.operaciones.despacho.application.port.out.ConsultarRepartidorDespachoPort;
import com.gestionenvios.operaciones.despacho.application.port.out.ManifiestoRepositoryPort;
import com.gestionenvios.operaciones.despacho.application.port.out.RepartoEnviosPort;
import com.gestionenvios.operaciones.despacho.domain.exception.CierreManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.InicioRepartoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.ManifiestoNoEncontradoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RegistroEntregaInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.envios.application.port.out.EnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.application.port.out.MovimientoEnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoEncontradoException;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepartoService implements RepartoUseCase {

    private final ManifiestoRepositoryPort manifiestoRepositoryPort;
    private final ConsultarRepartidorDespachoPort consultarRepartidorDespachoPort;
    private final RepartoEnviosPort repartoEnviosPort;
    private final EnvioRepositoryPort envioRepositoryPort;
    private final MovimientoEnvioRepositoryPort movimientoEnvioRepositoryPort;
    private final ApplicationEventPublisher eventos;

    @Override
    @Transactional
    public Manifiesto iniciarReparto(
            UUID manifiestoId,
            UUID repartidorId) {

        if (!consultarRepartidorDespachoPort.existeRepartidorActivo(repartidorId)) {
            throw new InicioRepartoInvalidoException(
                    "El repartidor no existe o está inactivo");
        }

        Manifiesto manifiesto = manifiestoRepositoryPort
                .buscarManifiestoParaActualizar(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId));

        if (!manifiesto.getRepartidorId().equals(repartidorId)) {
            throw new InicioRepartoInvalidoException(
                    "El manifiesto pertenece a otro repartidor");
        }

        Manifiesto iniciado = manifiesto.iniciarReparto();

        int procesados = repartoEnviosPort.iniciarReparto(
                manifiestoId,
                repartidorId);

        if (procesados != manifiesto.getTotalEnvios()) {
            throw new InicioRepartoInvalidoException(
                    "La cantidad de envíos disponibles no coincide con el manifiesto");
        }

        return manifiestoRepositoryPort.guardarManifiesto(iniciado);
    }

    @Override
    @Transactional
    public void registrarEntrega(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID repartidorId,
            String recibidoPor) {

        validarReparto(manifiestoId, repartidorId);

        Envio envio = buscarEnvioDelManifiesto(
                manifiestoId,
                codigoSeguimiento);

        envioRepositoryPort.guardarEnvio(envio.registrarEntrega());

        MovimientoEnvio movimiento = MovimientoEnvio.registrarEntrega(
                envio.getId(),
                manifiestoId,
                repartidorId,
                recibidoPor);

        movimientoEnvioRepositoryPort.guardarMovimiento(movimiento);

        eventos.publishEvent(
                new EnvioEntregado(
                        codigoSeguimiento,
                        "luis.tupiac@gmail.com"
                )
        );
    }

    @Override
    @Transactional
    public void registrarNoEntrega(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID repartidorId,
            String observacion) {

        validarReparto(manifiestoId, repartidorId);

        Envio envio = buscarEnvioDelManifiesto(
                manifiestoId,
                codigoSeguimiento);

        envioRepositoryPort.guardarEnvio(envio.registrarNoEntrega());

        MovimientoEnvio movimiento = MovimientoEnvio.registrarNoEntrega(
                envio.getId(),
                manifiestoId,
                repartidorId,
                observacion);

        movimientoEnvioRepositoryPort.guardarMovimiento(movimiento);
    }

    @Override
    @Transactional
    public Manifiesto cerrarManifiesto(
            UUID manifiestoId,
            UUID repartidorId) {

        if (!consultarRepartidorDespachoPort.existeRepartidorActivo(repartidorId)) {
            throw new CierreManifiestoInvalidoException(
                    "El repartidor no existe o está inactivo");
        }

        Manifiesto manifiesto = manifiestoRepositoryPort
                .buscarManifiestoParaActualizar(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId));

        if (!manifiesto.getRepartidorId().equals(repartidorId)) {
            throw new CierreManifiestoInvalidoException(
                    "El manifiesto pertenece a otro repartidor");
        }

        Manifiesto cerrado = manifiesto.cerrar();

        long finalizados = manifiestoRepositoryPort
                .contarEnviosFinalizados(manifiestoId);

        if (manifiesto.getTotalEnvios() <= 0
                || finalizados != manifiesto.getTotalEnvios()) {
            throw new CierreManifiestoInvalidoException(
                    "Todos los envíos deben tener un resultado antes de cerrar");
        }

        return manifiestoRepositoryPort.guardarManifiesto(cerrado);
    }

    private void validarReparto(UUID manifiestoId, UUID repartidorId) {

        if (!consultarRepartidorDespachoPort.existeRepartidorActivo(repartidorId)) {
            throw new RegistroEntregaInvalidoException(
                    "El repartidor no existe o está inactivo");
        }

        Manifiesto manifiesto = manifiestoRepositoryPort
                .buscarManifiestoParaActualizar(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId));

        if (!manifiesto.getRepartidorId().equals(repartidorId)) {
            throw new RegistroEntregaInvalidoException(
                    "El manifiesto pertenece a otro repartidor");
        }

        if (manifiesto.getEstado() != EstadoManifiesto.EN_RUTA) {
            throw new RegistroEntregaInvalidoException(
                    "El manifiesto debe estar EN_RUTA");
        }
    }

    private Envio buscarEnvioDelManifiesto(
            UUID manifiestoId,
            String codigoSeguimiento) {

        Envio envio = envioRepositoryPort
                .buscarEnvioPorCodigoParaActualizar(codigoSeguimiento)
                .orElseThrow(
                        () -> EnvioNoEncontradoException
                                .porCodigoSeguimiento(codigoSeguimiento));

        if (!movimientoEnvioRepositoryPort.envioEstaEnManifiesto(
                envio.getId(), manifiestoId)) {
            throw new RegistroEntregaInvalidoException(
                    "El envío no pertenece al manifiesto indicado");
        }

        return envio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ManifiestoListado> listarManifiestosPendientes(UUID repartidorId) {

        return manifiestoRepositoryPort.listarManifiestosPorRepartidorYEstado(
                repartidorId,
                EstadoManifiesto.PREPARADO);
    }
}