package com.gestionenvios.operaciones.empleados.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.entity.EmpleadoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper {
    EmpleadoEntity toEntity(Empleado empleado);
    Empleado toDomain(EmpleadoEntity empleadoEntity);
}
