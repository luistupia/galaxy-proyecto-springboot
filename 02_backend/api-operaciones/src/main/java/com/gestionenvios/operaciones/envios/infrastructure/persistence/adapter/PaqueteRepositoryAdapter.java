package com.gestionenvios.operaciones.envios.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.envios.application.port.out.PaqueteRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper.PaqueteMapper;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.repository.PaqueteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaqueteRepositoryAdapter implements PaqueteRepositoryPort {

    private final PaqueteRepository paqueteRepository;
    private final PaqueteMapper paqueteMapper;

    @Override
    public List<Paquete> guardarPaquetes(List<Paquete> paquetes) {

        var entidades = paquetes.stream()
                .map(paqueteMapper::toEntity)
                .toList();

        return paqueteRepository.saveAll(entidades)
                .stream()
                .map(paqueteMapper::toDomain)
                .toList();
    }

    @Override
    public List<Paquete> listarPaquetesPorEnvioId(UUID envioId) {

        return paqueteRepository.findByEnvioId(envioId)
                .stream()
                .map(paqueteMapper::toDomain)
                .toList();
    }
}