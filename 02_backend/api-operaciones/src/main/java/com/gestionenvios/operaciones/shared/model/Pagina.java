package com.gestionenvios.operaciones.shared.model;

import java.util.List;
import java.util.function.Function;

public record Pagina<T>(
        List<T> contenido,
        int numeroPagina,
        int tamanioPagina,
        long totalElementos,
        int totalPaginas) {

    public <R> Pagina<R> map(Function<? super T, ? extends R> mapper) {
        return new Pagina<>(
                contenido.stream().<R>map(mapper).toList(),
                numeroPagina,
                tamanioPagina,
                totalElementos,
                totalPaginas);
    }
}   