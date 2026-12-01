package com.gestionenvios.operaciones.empleados.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.empleados.application.port.out.EmpleadoRepositoryPort;
import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.entity.EmpleadoEntity;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.mapper.EmpleadoMapper;
import com.gestionenvios.operaciones.empleados.infrastructure.persistence.repository.EmpleadoRepository;
import com.gestionenvios.operaciones.shared.model.Pagina;
import com.gestionenvios.operaciones.shared.model.PaginaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmpleadoRepositoryAdapter implements EmpleadoRepositoryPort {

    private final EmpleadoRepository empleadoRepository;
    private final EmpleadoMapper empleadoMapper;

    @Override
    public Empleado guardarEmpleado(Empleado empleado){
        EmpleadoEntity entidad = empleadoMapper.toEntity(empleado);
        EmpleadoEntity guardado = empleadoRepository.save(entidad);

        return empleadoMapper.toDomain(guardado);
    }

    @Override
    public Optional<Empleado> buscarEmpleadoPorId(UUID empleadoId) {
        return empleadoRepository.findById(empleadoId)
                .map(empleadoMapper::toDomain);
    }

    @Override
    public Pagina<Empleado> listarEmpleados(
            String filtro,
            RolEmpleado rol,
            Boolean activo,
            int numeroPagina,
            int tamanioPagina) {

        Pageable paginacion = PageRequest.of(
                numeroPagina, tamanioPagina, Sort.by("nombreCompleto", "id"));

        String filtroBusqueda = "%" + (filtro == null ? "" : filtro.strip().toLowerCase()) + "%";

        Page<EmpleadoEntity> empleadosEntity = empleadoRepository.buscarEmpleados(
                filtroBusqueda, rol, activo, paginacion);

        return PaginaMapper.toPagina(empleadosEntity, empleadoMapper::toDomain);
    }

}
