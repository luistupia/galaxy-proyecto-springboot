package com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.PaqueteEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaqueteMapper {

    PaqueteEntity toEntity(Paquete paquete);

    Paquete toDomain(PaqueteEntity entity);
}