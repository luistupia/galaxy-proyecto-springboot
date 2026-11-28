package com.gestionenvios.operaciones.empleados.application.service;

import com.gestionenvios.operaciones.empleados.application.port.in.EmpleadoUseCase;
import com.gestionenvios.operaciones.empleados.application.port.out.EmpleadoRepositoryPort;
import com.gestionenvios.operaciones.empleados.domain.exception.EmpleadoNoEncontradoException;
import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.shared.model.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmpleadoService implements EmpleadoUseCase {

    private final EmpleadoRepositoryPort empleadoRepositoryPort;

    @Override
    public Empleado registrarEmpleado(Empleado empleado){

        Empleado nuevoEmpleado = Empleado.registrar(
                empleado.getNombreCompleto(),
                empleado.getRol());

        return empleadoRepositoryPort.guardarEmpleado(nuevoEmpleado);
    }

    @Override
    @Transactional
    public Empleado actualizarEmpleado(UUID empleadoId, Empleado empleado) {

        Empleado empleadoActual = buscarEmpleadoPorId(empleadoId);

        Empleado actualizado = empleadoActual.conDatos(
                empleado.getNombreCompleto(),
                empleado.getRol()
        );

        return empleadoRepositoryPort.guardarEmpleado(actualizado);
    }

    @Override
    public Empleado buscarEmpleadoPorId(UUID empleadoId) {

        return empleadoRepositoryPort.buscarEmpleadoPorId(empleadoId)
                .orElseThrow(
                        () -> EmpleadoNoEncontradoException.porId(empleadoId)
                );
    }

    @Override
    @Transactional
    public Empleado cambiarEstadoEmpleado(UUID empleadoId, boolean activo) {

        Empleado empleadoActual = buscarEmpleadoPorId(empleadoId);
        Empleado actualizado = empleadoActual.conEstado(activo);

        return empleadoRepositoryPort.guardarEmpleado(actualizado);
    }

    @Override
    public Pagina<Empleado> listarEmpleados(
            String filtro,
            RolEmpleado rol,
            Boolean activo,
            int numeroPagina,
            int tamanioPagina) {

        return empleadoRepositoryPort.listarEmpleados(
                filtro,
                rol,
                activo,
                numeroPagina,
                tamanioPagina
        );
    }
}
