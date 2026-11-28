package com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.MovimientoEnvioEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MovimientoEnvioMapper {

    MovimientoEnvioEntity toEntity(MovimientoEnvio movimiento);

    MovimientoEnvio toDomain(MovimientoEnvioEntity entity);
}