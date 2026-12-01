package com.gestionenvios.operaciones.shared.mail.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mailtrap")
public record MailtrapProperties(
        String url,
        long sandboxId,
        String token) {
}