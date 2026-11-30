package com.gestionenvios.operaciones.envios.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.application.port.out.EnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.EnvioEntity;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper.EnvioMapper;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.repository.EnvioRepository;
import com.gestionenvios.operaciones.shared.model.Pagina;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EnvioRepositoryAdapter implements EnvioRepositoryPort {

    private final EnvioRepository envioRepository;
    private final EnvioMapper envioMapper;

    @Override
    public Envio guardarEnvio(Envio envio) {

        EnvioEntity entidad = envioMapper.toEntity(envio);
        EnvioEntity guardado = envioRepository.saveAndFlush(entidad);

        return envioMapper.toDomain(guardado);
    }

    @Override
    public Optional<Envio> buscarEnvioPorId(UUID envioId) {
        return envioRepository.findById(envioId)
                .map(envioMapper::toDomain);
    }

    @Override
    public Optional<Envio> buscarEnvioPorCodigoSeguimiento(
            String codigoSeguimiento) {
        return envioRepository.findByCodigoSeguimiento(codigoSeguimiento)
                .map(envioMapper::toDomain);
    }

    @Override
    public Pagina<EnvioListado> listarEnvios(
            String filtro,
            EstadoEnvio estado,
            String ciudadEntrega,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina) {

        var paginacion = PageRequest.of(
                numeroPagina,
                tamanioPagina,
                Sort.by("fechaRegistro").descending()
                        .and(Sort.by("id").descending())
        );

        String textoBusqueda = filtro == null ? "" : filtro.strip();

        String ciudadBusqueda = ciudadEntrega == null
                || ciudadEntrega.isBlank()
                ? null
                : ciudadEntrega.strip();

        var pagina = envioRepository.buscarEnvios(
                textoBusqueda,
                estado,
                ciudadBusqueda,
                fechaDesde,
                fechaHasta,
                paginacion
        ).map(envioMapper::toListado);

        return new Pagina<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages()
        );
    }

    @Override
    public Optional<Envio> buscarEnvioPorCodigoParaActualizar(
            String codigoSeguimiento) {

        return envioRepository.buscarPorCodigoParaActualizar(codigoSeguimiento)
                .map(envioMapper::toDomain);
    }
}