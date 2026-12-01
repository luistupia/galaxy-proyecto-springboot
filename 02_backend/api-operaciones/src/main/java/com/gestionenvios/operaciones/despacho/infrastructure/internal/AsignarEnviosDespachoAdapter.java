package com.gestionenvios.operaciones.despacho.infrastructure.internal;

import com.gestionenvios.operaciones.despacho.application.port.out.AsignarEnviosDespachoPort;
import com.gestionenvios.operaciones.envios.application.port.in.EnvioUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AsignarEnviosDespachoAdapter
        implements AsignarEnviosDespachoPort {

    private final EnvioUseCase envioUseCase;

    @Override
    public void asignarEnviosAManifiesto(
            UUID manifiestoId,
            List<String> codigosSeguimiento,
            UUID registradoPor) {

        envioUseCase.asignarEnviosAManifiesto(
                manifiestoId,
                codigosSeguimiento,
                registradoPor);
    }

    @Override
    public void retirarEnvioDelManifiesto(
            UUID manifiestoId,
            String codigoSeguimiento,
            UUID registradoPor) {

        envioUseCase.retirarEnvioDelManifiestoDespacho(
                manifiestoId,
                codigoSeguimiento,
                registradoPor);
    }
}