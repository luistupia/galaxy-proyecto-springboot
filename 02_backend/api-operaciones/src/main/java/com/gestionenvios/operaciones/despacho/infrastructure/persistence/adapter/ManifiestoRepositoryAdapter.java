package com.gestionenvios.operaciones.despacho.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.port.out.ManifiestoRepositoryPort;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.mapper.ManifiestoMapper;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.repository.ManifiestoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ManifiestoRepositoryAdapter implements ManifiestoRepositoryPort {

    private final ManifiestoRepository manifiestoRepository;
    private final ManifiestoMapper manifiestoMapper;

    @Override
    public Manifiesto guardarManifiesto(Manifiesto manifiesto) {
        var entidad = manifiestoMapper.toEntity(manifiesto);
        var guardado = manifiestoRepository.save(entidad);

        return manifiestoMapper.toDomain(guardado);
    }

    @Override
    public Optional<Manifiesto> buscarManifiestoPorId(UUID manifiestoId) {
        return manifiestoRepository.findById(manifiestoId)
                .map(manifiestoMapper::toDomain);
    }

    @Override
    public List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId) {
        return manifiestoRepository.buscarEnviosPorManifiestoId(manifiestoId)
                .stream()
                .map(manifiestoMapper::toEnvioManifiesto)
                .toList();
    }
}