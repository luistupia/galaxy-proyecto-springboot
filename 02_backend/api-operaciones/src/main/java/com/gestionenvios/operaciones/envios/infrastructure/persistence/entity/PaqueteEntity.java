package com.gestionenvios.operaciones.envios.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "paquetes")
@Getter
@Setter
@NoArgsConstructor
public class PaqueteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "envio_id", nullable = false)
    private UUID envioId;

    @Column(nullable = false, length = 250)
    private String descripcion;

    @Column(name = "peso_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal pesoKg;
}