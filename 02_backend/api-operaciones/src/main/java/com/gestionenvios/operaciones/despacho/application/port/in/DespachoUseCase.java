package com.gestionenvios.operaciones.despacho.application.port.in;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;

import java.util.List;
import java.util.UUID;

public interface DespachoUseCase {
    Manifiesto crearManifiesto(
            Manifiesto manifiesto,
            List<String> codigosSeguimiento,
            UUID registradoPor);

    Manifiesto buscarManifiestoPorId(UUID manifiestoId);
    List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId);
}