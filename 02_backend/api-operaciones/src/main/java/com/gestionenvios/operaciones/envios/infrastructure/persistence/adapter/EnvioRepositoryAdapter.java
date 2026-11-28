package com.gestionenvios.operaciones.envios.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.envios.application.port.out.EnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.EnvioEntity;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper.EnvioMapper;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.repository.EnvioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EnvioRepositoryAdapter implements EnvioRepositoryPort {

    private final EnvioRepository envioRepository;
    private final EnvioMapper envioMapper;

    @Override
    public Envio guardarEnvio(Envio envio) {

        EnvioEntity entidad = envioMapper.toEntity(envio);
        EnvioEntity guardado = envioRepository.saveAndFlush(entidad);

        return envioMapper.toDomain(guardado);
    }

    @Override
    public Optional<Envio> buscarEnvioPorId(UUID envioId) {
        return envioRepository.findById(envioId)
                .map(envioMapper::toDomain);
    }

    @Override
    public Optional<Envio> buscarEnvioPorCodigoSeguimiento(
            String codigoSeguimiento) {
        return envioRepository.findByCodigoSeguimiento(codigoSeguimiento)
                .map(envioMapper::toDomain);
    }
}