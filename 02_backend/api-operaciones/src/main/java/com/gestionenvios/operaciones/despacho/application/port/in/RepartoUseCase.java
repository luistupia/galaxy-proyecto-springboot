package com.gestionenvios.operaciones.despacho.application.port.in;

import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;

import java.util.List;
import java.util.UUID;

public interface RepartoUseCase {

    Manifiesto iniciarReparto(
            UUID manifiestoId,
            UUID repartidorId);

    void registrarEntrega(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID repartidorId,
            String recibidoPor);

    void registrarNoEntrega(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID repartidorId,
            String observacion);

    Manifiesto cerrarManifiesto(
            UUID manifiestoId,
            UUID repartidorId);

    List<ManifiestoListado> listarManifiestosPendientes(UUID repartidorId);
}