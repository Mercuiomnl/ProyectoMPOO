package com.mpoo.mensajeria.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class MensajeTexto extends Mensaje {

    private String contenido;

    public MensajeTexto(long id, Usuario remitente, String contenido) {
        super(id, remitente);
        validarContenido(contenido);
        this.contenido = contenido.trim();
    }

    public MensajeTexto(long id, Usuario remitente, LocalDateTime fechaEnvio, String contenido) {
        super(id, remitente);
        validarContenido(contenido);
        this.contenido = contenido.trim();
    }

    private void validarContenido(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido del mensaje de texto no puede estar vacío.");
        }
    }

    public String getContenido() {
        return contenido;
    }

    public void editarContenido(String nuevoContenido) {
        validarContenido(nuevoContenido);
        this.contenido = nuevoContenido.trim();
    }

    @Override
    public String obtenerResumenContenido() {
        return Objects.toString(contenido, "");
    }
}