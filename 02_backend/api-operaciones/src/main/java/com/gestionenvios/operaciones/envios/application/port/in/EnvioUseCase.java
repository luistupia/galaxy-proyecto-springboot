package com.gestionenvios.operaciones.envios.application.port.in;

import com.gestionenvios.operaciones.envios.application.model.EnvioDetalle;
import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.shared.model.Pagina;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface EnvioUseCase {

    EnvioDetalle registrarEnvio(
            Envio envio,
            List<Paquete> paquetes);

    EnvioDetalle buscarEnvioPorCodigoSeguimiento(
            String codigoSeguimiento,
            boolean incluirPaquetes);

    List<Paquete> agregarPaquetes(
            String codigoSeguimiento,
            List<Paquete> paquetes);

    EnvioDetalle actualizarDestinatario(
            String codigoSeguimiento,
            Envio datosDestinatario);

    Pagina<EnvioListado> listarEnvios(
            String filtro,
            EstadoEnvio estado,
            String ciudadEntrega,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina);

    void asignarEnviosAManifiesto(
            UUID manifiestoId,
            List<String> codigosSeguimiento,
            UUID registradoPor);

    void retirarEnvioDelManifiestoDespacho(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID registradoPor);
}