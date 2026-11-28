package com.gestionenvios.operaciones.envios.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.EnvioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EnvioRepository extends JpaRepository<EnvioEntity, UUID> {

    Optional<EnvioEntity> findByCodigoSeguimiento(String codigoSeguimiento);
}