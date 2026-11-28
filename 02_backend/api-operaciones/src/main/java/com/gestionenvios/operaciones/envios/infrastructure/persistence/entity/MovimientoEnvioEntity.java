package com.gestionenvios.operaciones.envios.infrastructure.persistence.entity;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "movimientos_envio")
@Getter
@Setter
@NoArgsConstructor
public class MovimientoEnvioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "envio_id", nullable = false)
    private UUID envioId;

    @Column(name = "manifiesto_id")
    private UUID manifiestoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEnvio estado;

    @Column(name = "registrado_por", nullable = false)
    private UUID registradoPor;

    @Column(name = "recibido_por", length = 150)
    private String recibidoPor;

    @Column(length = 250)
    private String observacion;

    @Column(name = "fecha_movimiento", nullable = false, updatable = false)
    private OffsetDateTime fechaMovimiento;
}