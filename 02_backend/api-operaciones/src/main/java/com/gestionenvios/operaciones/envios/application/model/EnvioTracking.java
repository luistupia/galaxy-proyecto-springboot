package com.gestionenvios.operaciones.envios.application.model;

import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;

import java.util.List;

public record EnvioTracking(
        Envio envio,
        List<Paquete> paquetes,
        List<MovimientoEnvio> movimientos) {

    public EnvioTracking {
        paquetes = List.copyOf(paquetes);
        movimientos = List.copyOf(movimientos);
    }
}