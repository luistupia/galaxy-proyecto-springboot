package com.gestionenvios.operaciones.despacho.application.service;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.application.port.in.DespachoUseCase;
import com.gestionenvios.operaciones.despacho.application.port.out.AsignarEnviosDespachoPort;
import com.gestionenvios.operaciones.despacho.application.port.out.ConsultarRepartidorDespachoPort;
import com.gestionenvios.operaciones.despacho.application.port.out.ManifiestoRepositoryPort;
import com.gestionenvios.operaciones.despacho.domain.exception.ManifiestoNoEncontradoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RegistroManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.envios.application.port.out.ConsultarOperadorEnvioPort;
import com.gestionenvios.operaciones.envios.application.port.out.EnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.application.port.out.MovimientoEnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoEncontradoException;
import com.gestionenvios.operaciones.envios.domain.exception.RegistroEnvioInvalidoException;
import com.gestionenvios.operaciones.envios.domain.exception.RetiroEnvioDespachoInvalidoException;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.shared.model.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DespachoService implements DespachoUseCase {

    private final ManifiestoRepositoryPort manifiestoRepositoryPort;
    private final ConsultarRepartidorDespachoPort consultarRepartidorDespachoPort;
    private final AsignarEnviosDespachoPort asignarEnviosDespachoPort;
    private final EnvioRepositoryPort envioRepositoryPort;
    private final MovimientoEnvioRepositoryPort movimientoEnvioRepositoryPort;
    private final ConsultarOperadorEnvioPort consultarOperadorEnvioPort;

    @Override
    @Transactional
    public Manifiesto crearManifiesto(
            Manifiesto manifiesto,
            List<String> codigosSeguimiento,
            UUID registradoPor) {

        if (codigosSeguimiento == null || codigosSeguimiento.isEmpty()) {
            throw RegistroManifiestoInvalidoException.sinEnvios();
        }

        if (!consultarRepartidorDespachoPort.existeRepartidorActivo(
                manifiesto.getRepartidorId())) {
            throw RegistroManifiestoInvalidoException.repartidorNoValido();
        }

        int totalEnvios = Math.toIntExact(
                codigosSeguimiento.stream().distinct().count());

        Manifiesto nuevoManifiesto = Manifiesto.crear(
                manifiesto.getRepartidorId(),
                manifiesto.getZona(),
                totalEnvios);

        Manifiesto manifiestoGuardado = manifiestoRepositoryPort.guardarManifiesto(nuevoManifiesto);

        asignarEnviosDespachoPort.asignarEnviosAManifiesto(
                manifiestoGuardado.getId(),
                codigosSeguimiento,
                registradoPor);

        return manifiestoGuardado;
    }

    @Override
    @Transactional(readOnly = true)
    public Manifiesto buscarManifiestoPorId(UUID manifiestoId) {
        return manifiestoRepositoryPort.buscarManifiestoPorId(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId) {
        buscarManifiestoPorId(manifiestoId);
        return manifiestoRepositoryPort.listarEnviosPorManifiestoId(manifiestoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<ManifiestoListado> listarManifiestos(
            UUID repartidorId,
            EstadoManifiesto estado,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina) {

        return manifiestoRepositoryPort.listarManifiestos(
                repartidorId,
                estado,
                fechaDesde,
                fechaHasta,
                numeroPagina,
                tamanioPagina);
    }

    @Override
    @Transactional
    public void retirarEnvioDelManifiesto(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID registradoPor) {

        if (!consultarOperadorEnvioPort.existeOperadorActivo(registradoPor)) {
            throw RegistroEnvioInvalidoException.operadorNoValido();
        }

        Manifiesto manifiesto = manifiestoRepositoryPort
                .buscarManifiestoParaActualizar(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId));

        Manifiesto actualizado = manifiesto.descontarEnvio();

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

        Envio envioRetirado = envio.retirarDelManifiestoDespacho();

        movimientoEnvioRepositoryPort.eliminarAsignacion(
                envio.getId(),
                manifiestoId);

        envioRepositoryPort.guardarEnvio(envioRetirado);
        manifiestoRepositoryPort.guardarManifiesto(actualizado);
    }
}