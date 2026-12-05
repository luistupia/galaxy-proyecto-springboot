package com.gestionenvios.operaciones.despacho.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.despacho.application.model.EnvioManifiesto;
import com.gestionenvios.operaciones.despacho.application.model.ManifiestoListado;
import com.gestionenvios.operaciones.despacho.application.port.out.ManifiestoRepositoryPort;
import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.domain.model.Manifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.mapper.ManifiestoMapper;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.repository.ManifiestoRepository;
import com.gestionenvios.operaciones.shared.model.Pagina;
import com.gestionenvios.operaciones.shared.model.PaginaMapper;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ManifiestoRepositoryAdapter implements ManifiestoRepositoryPort {

    private final ManifiestoRepository manifiestoRepository;
    private final ManifiestoMapper manifiestoMapper;

    @Override
    public Manifiesto guardarManifiesto(Manifiesto manifiesto) {
        var entidad = manifiestoMapper.toEntity(manifiesto);
        var guardado = manifiestoRepository.save(entidad);

        return manifiestoMapper.toDomain(guardado);
    }

    @Override
    public Optional<Manifiesto> buscarManifiestoPorId(UUID manifiestoId) {
        return manifiestoRepository.findById(manifiestoId)
                .map(manifiestoMapper::toDomain);
    }

    @Override
    public List<EnvioManifiesto> listarEnviosPorManifiestoId(UUID manifiestoId) {
        return manifiestoRepository.buscarEnviosPorManifiestoId(manifiestoId)
                .stream()
                .map(manifiestoMapper::toEnvioManifiesto)
                .toList();
    }

    @Override
    public Pagina<ManifiestoListado> listarManifiestos(
            UUID repartidorId,
            EstadoManifiesto estado,
            OffsetDateTime fechaDesde,
            OffsetDateTime fechaHasta,
            int numeroPagina,
            int tamanioPagina) {

        var paginacion = PageRequest.of(
                numeroPagina,
                tamanioPagina,
                Sort.by("fechaCreacion").descending()
                        .and(Sort.by("id").descending()));

        var manifiestosEntity = manifiestoRepository.buscarManifiestos(
                repartidorId,
                estado,
                fechaDesde,
                fechaHasta,
                paginacion);

        return PaginaMapper.toPagina(manifiestosEntity, manifiestoMapper::toListado);
    }

    @Override
    public Optional<Manifiesto> buscarManifiestoParaActualizar(UUID manifiestoId) {
        return manifiestoRepository.buscarParaActualizar(manifiestoId)
                .map(manifiestoMapper::toDomain);
    }

    @Override
    public long contarEnviosFinalizados(UUID manifiestoId) {
        return manifiestoRepository.contarEnviosFinalizados(manifiestoId);
    }

    @Override
    public List<ManifiestoListado> listarManifiestosPorRepartidorYEstado(
            UUID repartidorId,
            EstadoManifiesto estado) {

        return manifiestoRepository
                .buscarManifiestosPorRepartidorYEstado(repartidorId, estado)
                .stream()
                .map(manifiestoMapper::toListado)
                .toList();
    }
}