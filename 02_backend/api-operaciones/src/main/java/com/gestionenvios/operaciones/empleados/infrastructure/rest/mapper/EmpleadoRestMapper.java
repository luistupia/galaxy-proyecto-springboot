package com.gestionenvios.operaciones.empleados.infrastructure.rest.mapper;

import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.infrastructure.rest.dto.ActualizarEmpleadoRequest;
import com.gestionenvios.operaciones.empleados.infrastructure.rest.dto.EmpleadoResponse;
import com.gestionenvios.operaciones.empleados.infrastructure.rest.dto.RegistrarEmpleadoRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpleadoRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activo", constant = "true")
    @Mapping(target = "conEstado", ignore = true)
    Empleado toDomain(RegistrarEmpleadoRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activo", ignore = true)    
    @Mapping(target = "conEstado", ignore = true)
    Empleado toDomain(ActualizarEmpleadoRequest request);

    EmpleadoResponse toResponse(Empleado empleado);
}