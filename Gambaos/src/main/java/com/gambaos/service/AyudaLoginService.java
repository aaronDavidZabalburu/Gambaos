package com.gambaos.service;

import com.gambaos.dto.request.IncidenciaAccesoRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AyudaLoginService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${gambaos.soporte.destinatarios}")
    private String[] destinatariosSoporte;

    public AyudaLoginService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoIncidencia(IncidenciaAccesoRequestDTO req) {
        if (mailPassword == null || mailPassword.isBlank()) {
            throw new IllegalStateException("Falta configurar spring.mail.password en application-secrets.yml.");
        }

        SimpleMailMessage correo = new SimpleMailMessage();
        correo.setFrom(remitente);
        correo.setTo(destinatariosSoporte);
        correo.setReplyTo(req.email());
        correo.setSubject("[Gambaos] " + req.referencia() + " · " + req.motivo());
        correo.setText(
                "Nueva incidencia de acceso registrada desde el portal Gambaos\n"
                + "------------------------------------------------------------\n"
                + "Referencia: " + req.referencia() + "\n"
                + "Fecha:      " + req.fecha() + "\n"
                + "Usuario:    " + req.nombre() + "\n"
                + "Correo:     " + req.email() + "\n"
                + "Motivo:     " + req.motivo() + "\n"
                + "Plataforma: " + req.plataforma() + "\n\n"
                + "Detalles del problema:\n"
                + req.mensaje() + "\n"
        );

        mailSender.send(correo);
        System.out.println(">>> Correo enviado correctamente a: " + String.join(", ", destinatariosSoporte));
    }
}