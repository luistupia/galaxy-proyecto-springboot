package com.gestionenvios.operaciones.empleados.infrastructure.persistence.entity;

import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "empleados")
@Getter
@Setter
@NoArgsConstructor
public class EmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RolEmpleado rol;

    @Column(nullable = false)
    private boolean activo = true;
}