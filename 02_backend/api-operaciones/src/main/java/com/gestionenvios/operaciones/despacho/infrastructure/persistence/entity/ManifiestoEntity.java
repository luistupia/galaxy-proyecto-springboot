package com.gestionenvios.operaciones.despacho.infrastructure.persistence.entity;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "manifiestos_salida")
@Getter
@Setter
@NoArgsConstructor
public class ManifiestoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "repartidor_id", nullable = false)
    private UUID repartidorId;

    @Column(nullable = false, length = 150)
    private String zona;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoManifiesto estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @Column(name = "fecha_salida")
    private OffsetDateTime fechaSalida;

    @Column(name = "total_envios", nullable = false)
    private int totalEnvios;
}