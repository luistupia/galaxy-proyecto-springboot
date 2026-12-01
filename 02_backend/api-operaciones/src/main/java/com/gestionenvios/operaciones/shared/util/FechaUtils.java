package com.gestionenvios.operaciones.shared.util;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public final class FechaUtils {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private FechaUtils() {}

    public static OffsetDateTime desde(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA).toOffsetDateTime();
    }

    public static OffsetDateTime hasta(LocalDate fecha) {
        return desde(fecha.plusDays(1));
    }
}