package com.mpoo.mensajeria.domain;

/**
 * Representa los posibles estados de lectura de un {@link Mensaje}
 * para cada destinatario dentro de una conversación.
 */
public enum EstadoMensaje {
    /** El destinatario aún no ha leído el mensaje. */
    NO_LEIDO,
    /** El destinatario ya ha marcado el mensaje como leído. */
    LEIDO
}