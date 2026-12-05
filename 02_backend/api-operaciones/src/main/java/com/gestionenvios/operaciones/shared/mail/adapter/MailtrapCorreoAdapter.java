package com.gestionenvios.operaciones.shared.mail.adapter;

import com.gestionenvios.operaciones.shared.mail.CorreoPort;
import com.gestionenvios.operaciones.shared.mail.config.MailtrapProperties;
import com.gestionenvios.operaciones.shared.mail.dto.MailtrapRequest;
import com.gestionenvios.operaciones.shared.mail.template.CorreoEntregaEnvio;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
@Profile("prod")
public class MailtrapCorreoAdapter implements CorreoPort {

    private final RestClient cliente;
    private final MailtrapProperties properties;

    public MailtrapCorreoAdapter(
            @Qualifier("mailtrapClient") RestClient cliente,
            MailtrapProperties properties) {

        this.cliente = cliente;
        this.properties = properties;
    }

    @Override
    public void notificarEntregaEnvio(
            String codigoSeguimiento,
            String destinatario) {

        var request = new MailtrapRequest(
                new MailtrapRequest.Direccion("envios@example.com"),
                List.of(new MailtrapRequest.Direccion(destinatario)),
                CorreoEntregaEnvio.ASUNTO,
                CorreoEntregaEnvio.PLANTILLA.formatted(codigoSeguimiento)
        );

        enviar(request);
    }

    private void enviar(MailtrapRequest request) {
        try {
            cliente.post()
                    .uri("/api/send/{id}", properties.sandboxId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {
            throw new RuntimeException(
                    "No se pudo enviar el correo",
                    exception
            );
        }
    }
}