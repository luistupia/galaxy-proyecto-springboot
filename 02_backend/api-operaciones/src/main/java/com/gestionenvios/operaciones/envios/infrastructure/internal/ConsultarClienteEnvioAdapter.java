package com.gestionenvios.operaciones.envios.infrastructure.internal;

import com.gestionenvios.operaciones.clientes.application.port.in.ClienteUseCase;
import com.gestionenvios.operaciones.clientes.domain.exception.ClienteNoEncontradoException;
import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.envios.application.port.out.ConsultarClienteEnvioPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ConsultarClienteEnvioAdapter implements ConsultarClienteEnvioPort {

    private final ClienteUseCase clienteUseCase;

    @Override
    public boolean existeClienteActivo(UUID clienteId) {
        try {
            Cliente cliente = clienteUseCase.buscarClientePorId(clienteId);
            return cliente.isActivo();
        } catch (ClienteNoEncontradoException exception) {
            return false;
        }
    }
}