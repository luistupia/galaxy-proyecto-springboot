package com.gestionenvios.operaciones.envios.infrastructure.internal;

import com.gestionenvios.operaciones.empleados.application.port.in.EmpleadoUseCase;
import com.gestionenvios.operaciones.empleados.domain.exception.EmpleadoNoEncontradoException;
import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.envios.application.port.out.ConsultarOperadorEnvioPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ConsultarOperadorEnvioAdapter implements ConsultarOperadorEnvioPort {

    private final EmpleadoUseCase empleadoUseCase;

    @Override
    public boolean existeOperadorActivo(UUID empleadoId) {
        try {
            Empleado empleado = empleadoUseCase.buscarEmpleadoPorId(empleadoId);

            return empleado.isActivo()
                    && empleado.getRol() == RolEmpleado.OPERADOR;

        } catch (EmpleadoNoEncontradoException exception) {
            return false;
        }
    }
}