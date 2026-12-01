package com.gestionenvios.operaciones.envios.infrastructure.persistence.adapter;

import com.gestionenvios.operaciones.envios.application.port.out.MovimientoEnvioRepositoryPort;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.MovimientoEnvio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.mapper.MovimientoEnvioMapper;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.repository.MovimientoEnvioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MovimientoEnvioRepositoryAdapter
        implements MovimientoEnvioRepositoryPort {

    private final MovimientoEnvioRepository movimientoEnvioRepository;
    private final MovimientoEnvioMapper movimientoEnvioMapper;

    @Override
    public MovimientoEnvio guardarMovimiento(MovimientoEnvio movimiento) {

        var entidad = movimientoEnvioMapper.toEntity(movimiento);

        var guardado = movimientoEnvioRepository.save(entidad);

        return movimientoEnvioMapper.toDomain(guardado);
    }

    @Override
    public List<MovimientoEnvio> listarMovimientosPorManifiestoId(
            UUID manifiestoId) {

        return movimientoEnvioRepository
                .findByManifiestoIdOrderByFechaMovimientoAscIdAsc(manifiestoId)
                .stream()
                .map(movimientoEnvioMapper::toDomain)
                .toList();
    }

    @Override
    public List<MovimientoEnvio> listarMovimientosPorCodigoSeguimiento(
            String codigoSeguimiento) {

        return movimientoEnvioRepository
                .buscarPorCodigoSeguimiento(codigoSeguimiento)
                .stream()
                .map(movimientoEnvioMapper::toDomain)
                .toList();
    }

    @Override
    public boolean envioEstaEnManifiesto(UUID envioId, UUID manifiestoId) {
        return movimientoEnvioRepository
                .existsByEnvioIdAndManifiestoIdAndEstado(
                        envioId,
                        manifiestoId,
                        EstadoEnvio.ASIGNADO_A_REPARTIDOR);
    }

    @Override
    public void eliminarAsignacion(UUID envioId, UUID manifiestoId) {
        movimientoEnvioRepository.deleteByEnvioIdAndManifiestoIdAndEstado(
                envioId,
                manifiestoId,
                EstadoEnvio.ASIGNADO_A_REPARTIDOR);
    }
}