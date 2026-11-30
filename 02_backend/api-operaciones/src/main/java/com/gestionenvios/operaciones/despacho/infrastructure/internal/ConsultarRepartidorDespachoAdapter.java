package com.gestionenvios.operaciones.despacho.infrastructure.internal;

import com.gestionenvios.operaciones.despacho.application.port.out.ConsultarRepartidorDespachoPort;
import com.gestionenvios.operaciones.empleados.application.port.in.EmpleadoUseCase;
import com.gestionenvios.operaciones.empleados.domain.exception.EmpleadoNoEncontradoException;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ConsultarRepartidorDespachoAdapter
        implements ConsultarRepartidorDespachoPort {

    private final EmpleadoUseCase empleadoUseCase;

    @Override
    public boolean existeRepartidorActivo(UUID repartidorId) {
        try {
            var empleado = empleadoUseCase.buscarEmpleadoPorId(repartidorId);
            return empleado.isActivo()
                    && empleado.getRol() == RolEmpleado.REPARTIDOR;

        } catch (EmpleadoNoEncontradoException exception) {
            return false;
        }
    }
}