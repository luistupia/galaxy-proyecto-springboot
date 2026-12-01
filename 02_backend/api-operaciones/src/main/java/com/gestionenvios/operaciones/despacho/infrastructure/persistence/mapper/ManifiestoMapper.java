package com.gestionenvios.operaciones.despacho.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.entity.ManifiestoEntity;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection.EnvioManifiestoProjection;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection.ManifiestoListadoProjection;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ManifiestoMapper {

    ManifiestoEntity toEntity(Manifiesto manifiesto);

    Manifiesto toDomain(ManifiestoEntity entity);

    EnvioManifiesto toEnvioManifiesto(EnvioManifiestoProjection projection);

    ManifiestoListado toListado(ManifiestoListadoProjection projection);
}