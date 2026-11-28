package com.gestionenvios.operaciones.clientes.infrastructure.rest.mapper;

import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.ActualizarClienteRequest;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.ClienteResponse;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.CrearClienteRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClienteRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activo", constant = "true")
    Cliente toDomain(CrearClienteRequest request);

    ClienteResponse toResponse(Cliente cliente);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activo", ignore = true)
    Cliente toDomain(ActualizarClienteRequest request);
}