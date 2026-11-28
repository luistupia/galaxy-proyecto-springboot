package com.gestionenvios.operaciones.clientes.application.service;

import com.gestionenvios.operaciones.clientes.application.port.in.ClienteUseCase;
import com.gestionenvios.operaciones.clientes.domain.exception.ClienteNoEncontradoException;
import com.gestionenvios.operaciones.clientes.domain.exception.ClienteRegistradoException;
import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.clientes.application.port.out.ClienteRepositoryPort;
import com.gestionenvios.operaciones.shared.model.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClienteService implements ClienteUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;

    @Override
    public Cliente registrarCliente(Cliente cliente) {
        boolean existeCliente = clienteRepositoryPort.existeClientePorNumeroDocumento(cliente.getNumeroDocumento());

        if (existeCliente) {
            throw new ClienteRegistradoException(cliente.getNumeroDocumento());
        }

        Cliente nuevo = Cliente.registrar(
                cliente.getNombreCompleto(), cliente.getNumeroDocumento(),
                cliente.getTelefono(), cliente.getCorreo());

        return clienteRepositoryPort.guardarCliente(nuevo);
    }

    @Override
    public Cliente buscarClientePorNumeroDocumento(String numeroDocumento) {
        Optional<Cliente> resultado =
                clienteRepositoryPort.buscarClientePorNumeroDocumento(numeroDocumento);

        return resultado.orElseThrow(
                () -> ClienteNoEncontradoException.porNumeroDocumento(numeroDocumento)
        );
    }

    @Override
    public Cliente actualizarCliente(UUID clienteId, Cliente cliente) {

        Cliente clienteActual = clienteRepositoryPort
                .buscarClientePorId(clienteId)
                .orElseThrow(
                        () -> ClienteNoEncontradoException.porId(clienteId)
                );

        clienteRepositoryPort
                .buscarClientePorNumeroDocumento(cliente.getNumeroDocumento())
                .filter(encontrado -> !encontrado.getId().equals(clienteId))
                .ifPresent(encontrado -> {
                    throw new ClienteRegistradoException(
                            cliente.getNumeroDocumento()
                    );
                });

        Cliente clienteActualizado = clienteActual.conDatos(
                cliente.getNombreCompleto(),
                cliente.getNumeroDocumento(),
                cliente.getTelefono(),
                cliente.getCorreo()
        );

        return clienteRepositoryPort.guardarCliente(clienteActualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Cliente> listarClientes(
            String filtro,
            int numeroPagina,
            int tamanioPagina) {

        return clienteRepositoryPort.listarClientes(
                filtro,
                numeroPagina,
                tamanioPagina
        );
    }

    @Override
    public Cliente buscarClientePorId(UUID clienteId) {

        return clienteRepositoryPort.buscarClientePorId(clienteId)
                .orElseThrow(
                        () -> ClienteNoEncontradoException.porId(clienteId));
    }
}