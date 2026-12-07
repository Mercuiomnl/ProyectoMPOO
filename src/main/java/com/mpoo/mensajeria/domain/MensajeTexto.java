package com.mpoo.mensajeria.domain;

import java.util.Objects;

/**
 * Representa un mensaje de texto plano que hereda de {@link Mensaje}.
 */
public class MensajeTexto extends Mensaje {

    private String contenido;

    /**
     * Crea un mensaje de texto validando que su contenido no esté vacío.
     *
     * @param id        identificador único del mensaje
     * @param remitente usuario que envía el mensaje
     * @param contenido texto del mensaje (no nulo ni en blanco)
     */
    public MensajeTexto(long id, Usuario remitente, String contenido) {
        super(id, remitente);
        validarContenido(contenido);
        this.contenido = contenido.trim();
    }

    /**
     * Valida que el texto del mensaje no sea nulo ni esté vacío.
     *
     * @param contenido texto a validar
     */
    private void validarContenido(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido del mensaje de texto no puede estar vacío.");
        }
    }

    /**
     * Devuelve el contenido textual del mensaje.
     *
     * @return texto del mensaje
     */
    public String getContenido() {
        return contenido;
    }

    /**
     * Actualiza el contenido textual del mensaje validando que no quede vacío.
     *
     * @param nuevoContenido nuevo texto del mensaje
     */
    public void editarContenido(String nuevoContenido) {
        validarContenido(nuevoContenido);
        this.contenido = nuevoContenido.trim();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String obtenerResumenContenido() {
        return Objects.toString(contenido, "");
    }
}