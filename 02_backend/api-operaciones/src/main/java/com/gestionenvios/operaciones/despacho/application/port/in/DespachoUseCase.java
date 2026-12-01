package com.gestionenvios.operaciones.despacho.application.port.in;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.shared.model.Pagina;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface DespachoUseCase {
    Manifiesto crearManifiesto(
            Manifiesto manifiesto,
            List<String> codigosSeguimiento,
            UUID registradoPor);

    Manifiesto buscarManifiestoPorId(UUID manifiestoId);

    List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId);

    Pagina<ManifiestoListado> listarManifiestos(
            UUID repartidorId,
            EstadoManifiesto estado,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina);

    void retirarEnvioDelManifiesto(
                UUID manifiestoId,
                String codigoSeguimiento,
                UUID registradoPor);
}