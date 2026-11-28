package com.gestionenvios.operaciones.empleados.application.port.in;

import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.shared.model.Pagina;

import java.util.UUID;

public interface EmpleadoUseCase {

    Empleado registrarEmpleado(Empleado empleado);

    Empleado actualizarEmpleado(UUID empleadoId, Empleado empleado);

    Empleado buscarEmpleadoPorId(UUID empleadoId);

    Empleado cambiarEstadoEmpleado(UUID empleadoId, boolean activo);

    Pagina<Empleado> listarEmpleados(
            String filtro,
            RolEmpleado rol,
            Boolean activo,
            int numeroPagina,
            int tamanioPagina
    );
}
