package com.gestionenvios.operaciones.envios.infrastructure.rest.mapper;

import com.gestionenvios.operaciones.envios.application.model.EnvioDetalle;
import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.application.model.EnvioTracking;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.ActualizarDestinatarioRequest;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.EnvioListadoResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.EnvioResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.EnvioTrackingResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.MovimientoEnvioResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.PaqueteResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.RegistrarEnvioRequest;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.RegistrarPaqueteRequest;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EnvioRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codigoSeguimiento", ignore = true)
    @Mapping(target = "estado", constant = "INGRESADO")
    @Mapping(target = "fechaRegistro", ignore = true)
    Envio toDomain(RegistrarEnvioRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "envioId", ignore = true)
    Paquete toDomain(RegistrarPaqueteRequest request);

    List<Paquete> toDomainPaquetes(List<RegistrarPaqueteRequest> paquetes);

    @Mapping(target = ".", source = "envio")
    @Mapping(target = "paquetes", source = "paquetes")
    EnvioResponse toResponse(EnvioDetalle detalle);

    PaqueteResponse toResponse(Paquete paquete);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nombreDestinatario", source = "nombreDestinatario")
    @Mapping(target = "telefonoDestinatario", source = "telefonoDestinatario")
    @Mapping(target = "direccionEntrega", source = "direccionEntrega")
    @Mapping(target = "ciudadEntrega", source = "ciudadEntrega")
    @Mapping(target = "referenciaEntrega", source = "referenciaEntrega")
    Envio toDomain(ActualizarDestinatarioRequest request);

    EnvioListadoResponse toResponse(EnvioListado listado);

    @Mapping(target = ".", source = "envio")
    @Mapping(target = "paquetes", source = "paquetes")
    @Mapping(target = "movimientos", source = "movimientos")
    EnvioTrackingResponse toResponse(EnvioTracking tracking);

    MovimientoEnvioResponse toResponse(MovimientoEnvio movimiento);
}