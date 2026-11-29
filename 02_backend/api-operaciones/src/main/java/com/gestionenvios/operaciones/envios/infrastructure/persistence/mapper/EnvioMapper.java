package com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.EnvioEntity;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.projection.EnvioListadoProjection;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnvioMapper {

    EnvioEntity toEntity(Envio envio);

    Envio toDomain(EnvioEntity entity);

    EnvioListado toListado(EnvioListadoProjection projection);
}