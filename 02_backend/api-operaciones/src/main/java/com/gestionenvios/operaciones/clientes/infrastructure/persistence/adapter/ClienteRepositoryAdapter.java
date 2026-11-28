package com.gestionenvios.operaciones.clientes.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.clientes.application.port.out.ClienteRepositoryPort;
import com.gestionenvios.operaciones.clientes.infrastructure.persistence.entity.ClienteEntity;
import com.gestionenvios.operaciones.clientes.infrastructure.persistence.mapper.ClienteMapper;
import com.gestionenvios.operaciones.clientes.infrastructure.persistence.repository.ClienteRepository;
import com.gestionenvios.operaciones.shared.model.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ClienteRepositoryAdapter implements ClienteRepositoryPort {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Override
    public Cliente guardarCliente(Cliente cliente) {
        ClienteEntity entidad = clienteMapper.toEntity(cliente);
        ClienteEntity guardado = clienteRepository.save(entidad);

        return clienteMapper.toDomain(guardado);
    }

    @Override
    public Optional<Cliente> buscarClientePorNumeroDocumento(
            String numeroDocumento) {
        return clienteRepository.findByNumeroDocumento(numeroDocumento)
                .map(clienteMapper::toDomain);
    }

    @Override
    public boolean existeClientePorNumeroDocumento(String numeroDocumento) {
        return clienteRepository.existsByNumeroDocumento(numeroDocumento);
    }

    @Override
    public Optional<Cliente> buscarClientePorId(UUID clienteId) {

        return clienteRepository.findById(clienteId)
                .map(clienteMapper::toDomain);
    }

    @Override
    public Pagina<Cliente> listarClientes(
            String filtro,
            int numeroPagina,
            int tamanioPagina) {

        Pageable paginacion = PageRequest.of(
                numeroPagina,
                tamanioPagina,
                Sort.by("nombreCompleto").ascending()
                        .and(Sort.by("id").ascending())
        );

        String filtroBusqueda = filtro == null ? "" : filtro.strip();

        Page<ClienteEntity> pagina = filtroBusqueda.isEmpty()
                ? clienteRepository.findAll(paginacion)
                : clienteRepository.buscarClientes(
                filtroBusqueda,
                paginacion
        );

        List<Cliente> clientes = pagina.getContent()
                .stream()
                .map(clienteMapper::toDomain)
                .toList();

        return new Pagina<>(
                clientes,
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages()
        );
    }
}