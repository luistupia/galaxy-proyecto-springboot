package com.gestionenvios.operaciones.shared.mail.template;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CorreoSeguimiento {

    public final String ASUNTO = "Tu envío fue entregado";

    public final String PLANTILLA = """
            Hola,

            Te informamos que tu envío con código %s fue entregado.

            Gracias por confiar en nosotros.
            """;
}