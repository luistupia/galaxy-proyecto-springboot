package com.gestionenvios.operaciones.clientes.infrastructure.persistence.mapper;

import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.clientes.infrastructure.persistence.entity.ClienteEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClienteMapper {
    ClienteEntity toEntity(Cliente cliente);

    Cliente toDomain(ClienteEntity entity);
}
