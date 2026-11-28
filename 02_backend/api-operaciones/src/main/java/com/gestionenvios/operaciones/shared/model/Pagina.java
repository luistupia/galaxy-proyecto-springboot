package com.gestionenvios.operaciones.shared.model;

import java.util.List;

public record Pagina<T>(
        List<T> contenido,
        int numeroPagina,
        int tamanioPagina,
        long totalElementos,
        int totalPaginas
) {}