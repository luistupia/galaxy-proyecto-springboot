package com.gestionenvios.operaciones.despacho.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.despacho.application.port.out.RepartoEnviosPort;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.repository.ManifiestoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RepartoEnviosAdapter implements RepartoEnviosPort {

    private final ManifiestoRepository manifiestoRepository;

    @Override
    public int iniciarReparto(UUID manifiestoId, UUID repartidorId) {

        return manifiestoRepository.iniciarReparto(
                manifiestoId,
                repartidorId);
    }
}