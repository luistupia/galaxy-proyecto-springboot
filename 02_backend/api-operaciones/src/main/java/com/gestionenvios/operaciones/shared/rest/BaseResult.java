package com.gestionenvios.operaciones.shared.rest;

public record BaseResult<T>(
        int status,
        String mensaje,
        T data
) {}