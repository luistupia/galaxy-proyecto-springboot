package com.gestionenvios.operaciones.clientes.application.port.in;

import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.shared.model.Pagina;

import java.util.UUID;

public interface ClienteUseCase {

    Cliente registrarCliente(Cliente cliente);

    Cliente actualizarCliente(UUID clienteId, Cliente cliente);

    Cliente buscarClientePorNumeroDocumento(String numeroDocumento);

    Pagina<Cliente> listarClientes(
            String filtro,
            int numeroPagina,
            int tamanioPagina
    );

    Cliente buscarClientePorId(UUID clienteId);
}
