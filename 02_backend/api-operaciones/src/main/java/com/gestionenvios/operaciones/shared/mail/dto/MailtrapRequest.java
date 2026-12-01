package com.gestionenvios.operaciones.shared.mail.dto;

import java.util.List;

public record MailtrapRequest(
        Direccion from,
        List<Direccion> to,
        String subject,
        String text) {

    public record Direccion(String email) {
    }
}