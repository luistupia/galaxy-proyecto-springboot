package com.gestionenvios.operaciones.shared.mail.template;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CorreoEntregaEnvio {

    public final String ASUNTO = "Tu envío fue entregado";

    public final String PLANTILLA = """
            Hola,

            Tu envío con código %s fue entregado.

            Gracias por confiar en nosotros.
            """;
}