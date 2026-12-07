
package com.mpoo.mensajeria.exception;

/**
 * Indica que se intentó realizar una operación inválida con un contacto.
 *
 * @author Integrante 1
 */
public class ContactoInvalidoException extends MensajeriaException {

    /**
     * Construye la excepción con un mensaje.
     *
     * @param mensaje descripción del error
     */
    public ContactoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
