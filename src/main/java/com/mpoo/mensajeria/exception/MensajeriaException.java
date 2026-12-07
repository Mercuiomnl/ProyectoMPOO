
package com.mpoo.mensajeria.exception;

/**
 * Excepción base para los errores de la aplicación de mensajería.
 *
 * @author Integrante 1
 */
public class MensajeriaException extends RuntimeException {

    /**
     * Construye una excepción con un mensaje.
     *
     * @param mensaje descripción del error
     */
    public MensajeriaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una excepción con un mensaje y una causa.
     *
     * @param mensaje descripción del error
     * @param causa error que originó esta excepción
     */
    public MensajeriaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
