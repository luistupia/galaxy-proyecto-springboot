package com.gestionenvios.operaciones.clientes.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Cliente {

    private UUID id;
    private String nombreCompleto;
    private String numeroDocumento;
    private String telefono;
    private String correo;
    private boolean activo;

    public static Cliente registrar(String nombreCompleto, String numeroDocumento,
                                    String telefono, String correo) {
        return new Cliente(null, nombreCompleto, numeroDocumento, telefono, correo, true);
    }

    public Cliente conDatos(String nombreCompleto, String numeroDocumento,
                            String telefono, String correo) {
        return new Cliente(this.id, nombreCompleto, numeroDocumento, telefono, correo, this.activo);
    }

}