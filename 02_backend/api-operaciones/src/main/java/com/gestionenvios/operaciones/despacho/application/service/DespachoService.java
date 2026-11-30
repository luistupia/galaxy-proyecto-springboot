package com.gestionenvios.operaciones.despacho.application.service;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.port.in.DespachoUseCase;
import com.gestionenvios.operaciones.despacho.application.port.out.AsignarEnviosDespachoPort;
import com.gestionenvios.operaciones.despacho.application.port.out.ConsultarRepartidorDespachoPort;
import com.gestionenvios.operaciones.despacho.application.port.out.ManifiestoRepositoryPort;
import com.gestionenvios.operaciones.despacho.domain.exception.ManifiestoNoEncontradoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RegistroManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DespachoService implements DespachoUseCase {

    private final ManifiestoRepositoryPort manifiestoRepositoryPort;
    private final ConsultarRepartidorDespachoPort consultarRepartidorDespachoPort;
    private final AsignarEnviosDespachoPort asignarEnviosDespachoPort;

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

        Manifiesto nuevoManifiesto  = Manifiesto.crear(
                manifiesto.getRepartidorId(),
                manifiesto.getZona()
        );

        Manifiesto manifiestoGuardado = manifiestoRepositoryPort.guardarManifiesto(nuevoManifiesto);

        asignarEnviosDespachoPort.asignarEnviosAManifiesto(
                manifiestoGuardado.getId(),
                codigosSeguimiento,
                registradoPor
        );

        return manifiestoGuardado;
    }

    @Override
    @Transactional(readOnly = true)
    public Manifiesto buscarManifiestoPorId(UUID manifiestoId) {
        return manifiestoRepositoryPort.buscarManifiestoPorId(manifiestoId)
                .orElseThrow(
                        () -> ManifiestoNoEncontradoException.porId(manifiestoId)
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId) {
        buscarManifiestoPorId(manifiestoId);
        return manifiestoRepositoryPort.listarEnviosPorManifiestoId(manifiestoId);
    }
}