package com.gestionenvios.operaciones.shared.model;

import java.util.function.Function;

import lombok.experimental.UtilityClass;
import org.springframework.data.domain.Page;


@UtilityClass
public final class PaginaMapper {
    public <E, D> Pagina<D> toPagina(Page<E> page, Function<E, D> mapper) {
        return new Pagina<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
