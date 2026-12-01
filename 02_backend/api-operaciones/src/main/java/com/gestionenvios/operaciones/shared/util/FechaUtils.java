package com.gestionenvios.operaciones.shared.util;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class FechaUtils {

    private final ZoneId ZONA = ZoneId.of("America/Lima");

    public OffsetDateTime desde(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA).toOffsetDateTime();
    }

    public OffsetDateTime hasta(LocalDate fecha) {
        return desde(fecha.plusDays(1));
    }
}