package com.ironempire.service.contacto;

import com.ironempire.dto.request.contacto.EnviarContactoRequest;
import com.ironempire.exception.ErrorEnvioCorreoException;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class EnviarContactoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Value("${contacto.email.destinatario}")
    private String destinatario;

    @Value("${spring.mail.password:}")
    private String contrasenia;

    public void enviarContacto(EnviarContactoRequest request) {

        /*
         * hasText() devuelve true si el string contiene al menos un carácter que no sea
         * un espacio en blanco, por lo tanto evita null, vacío ("") y solo espacios
         * ("  ") de una.
         */
        if (!StringUtils.hasText(remitente)
                || !StringUtils.hasText(contrasenia)
                || !StringUtils.hasText(destinatario)) {

            throw new ErrorEnvioCorreoException(
                    "La configuración del servicio de correo está incompleta.");
        }

        String telefono = StringUtils.hasText(request.getTelefono())
                ? request.getTelefono().trim()
                : "No proporcionado";

        /*
         * Se utiliza "SimpleMailMessage" ya que la necesidad es simplemente enviar un
         * correo de texto plano, sin archivos adjuntos ni contenido HTML.
         */
        SimpleMailMessage correo = new SimpleMailMessage();

        correo.setFrom(remitente);
        correo.setTo(destinatario);
        /*
         * Establece el email proporcionado por el visitante como dirección de
         * respuesta.
         * De esta manera, al responder el correo recibido, la respuesta se enviará
         * directamente a la persona que completó el formulario de contacto.
         */
        correo.setReplyTo(request.getEmail().trim());

        correo.setSubject("Nueva consulta - Iron Empire");

        correo.setText("""
                Se recibió una nueva consulta desde el formulario de contacto de Iron Empire.

                DATOS DE LA PERSONA:

                Nombre: %s
                Teléfono: %s
                Email: %s

                MENSAJE:

                %s
                """.formatted(
                request.getNombre().trim(),
                telefono,
                request.getEmail().trim(),
                request.getMensaje().trim()));

        try {

            mailSender.send(correo);

        } catch (MailException exception) {

            throw new ErrorEnvioCorreoException(
                    "No se pudo enviar el mensaje de contacto.",
                    exception);
        }
    }
}