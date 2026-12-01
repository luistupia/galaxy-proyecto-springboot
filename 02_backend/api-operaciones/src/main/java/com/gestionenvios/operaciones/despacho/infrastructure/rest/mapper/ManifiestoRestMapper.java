package com.gestionenvios.operaciones.despacho.infrastructure.rest.mapper;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.CrearManifiestoRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.EnvioManifiestoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoListadoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ManifiestoRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", constant = "PREPARADO")
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaSalida", ignore = true)
    @Mapping(target = "totalEnvios", ignore = true)
    Manifiesto toDomain(CrearManifiestoRequest request);

    ManifiestoResponse toResponse(Manifiesto manifiesto);

    EnvioManifiestoResponse toResponse(EnvioManifiesto envio);

    ManifiestoListadoResponse toResponse(ManifiestoListado manifiesto);
}