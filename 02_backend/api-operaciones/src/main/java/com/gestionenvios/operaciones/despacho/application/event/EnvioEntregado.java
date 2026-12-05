package com.gestionenvios.operaciones.despacho.application.event;

public record EnvioEntregado(
        String codigoSeguimiento,
        String correoDestinatario
) {}