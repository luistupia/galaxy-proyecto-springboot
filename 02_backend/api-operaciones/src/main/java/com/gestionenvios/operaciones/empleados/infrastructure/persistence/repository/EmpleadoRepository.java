package com.gestionenvios.operaciones.empleados.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.entity.EmpleadoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface EmpleadoRepository extends JpaRepository<EmpleadoEntity, UUID> {

    @Query("""
            SELECT e
            FROM EmpleadoEntity e
            WHERE LOWER(e.nombreCompleto)
                      LIKE LOWER(CONCAT('%', :filtro, '%'))
              AND (:rol IS NULL OR e.rol = :rol)
              AND (:activo IS NULL OR e.activo = :activo)
            """)
    Page<EmpleadoEntity> buscarEmpleados( @Param("filtro") String filtro,
                                    @Param("rol") RolEmpleado rol,
                                    @Param("activo") Boolean activo, Pageable pageable);

}
