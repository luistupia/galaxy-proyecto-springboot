package com.gestionenvios.operaciones.envios.application.model;

import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;

import java.util.List;

public record EnvioDetalle(
        Envio envio,
        List<Paquete> paquetes) {
}