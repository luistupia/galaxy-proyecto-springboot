package com.gestionenvios.operaciones.empleados.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.entity.EmpleadoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper {
    
    EmpleadoEntity toEntity(Empleado empleado);

    @Mapping(target = "conEstado", ignore = true)
    Empleado toDomain(EmpleadoEntity empleadoEntity);
}
