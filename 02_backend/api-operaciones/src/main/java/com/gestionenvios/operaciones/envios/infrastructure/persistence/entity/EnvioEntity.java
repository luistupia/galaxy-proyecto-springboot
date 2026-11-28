package com.gestionenvios.operaciones.envios.infrastructure.persistence.entity;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "envios")
@Getter
@Setter
@NoArgsConstructor
public class EnvioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Generated(event = EventType.INSERT)
    @Column(name = "codigo_seguimiento", nullable = false, unique = true, length = 30, insertable = false, updatable = false)
    private String codigoSeguimiento;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "nombre_remitente", nullable = false, length = 150)
    private String nombreRemitente;

    @Column(length = 500)
    private String contenido;

    @Column(name = "nombre_destinatario", nullable = false, length = 150)
    private String nombreDestinatario;

    @Column(name = "telefono_destinatario", nullable = false, length = 20)
    private String telefonoDestinatario;

    @Column(name = "direccion_entrega", nullable = false, length = 250)
    private String direccionEntrega;

    @Column(name = "referencia_entrega", length = 250)
    private String referenciaEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEnvio estado;

    @Column(name = "registrado_por", nullable = false)
    private UUID registradoPor;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private OffsetDateTime fechaRegistro;

    @Column(name = "ciudad_entrega", nullable = false, length = 100)
    private String ciudadEntrega;
}