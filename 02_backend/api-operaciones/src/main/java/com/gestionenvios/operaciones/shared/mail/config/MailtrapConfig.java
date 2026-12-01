package com.gestionenvios.operaciones.shared.mail.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(MailtrapProperties.class)
public class MailtrapConfig {

    @Bean
    public RestClient mailtrapClient(MailtrapProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.url())
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + properties.token())
                .build();
    }
}