package com.gestionenvios.operaciones.envios.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.PaqueteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaqueteRepository extends JpaRepository<PaqueteEntity, UUID> {

    List<PaqueteEntity> findByEnvioId(UUID envioId);
}