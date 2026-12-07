
package com.mpoo.mensajeria.exception;

/**
 * Indica que un usuario solicitado no existe en el repositorio.
 *
 * @author Integrante 1
 */
public class UsuarioNoEncontradoException extends MensajeriaException {

    /**
     * Construye la excepción con un mensaje.
     *
     * @param mensaje descripción del error
     */
    public UsuarioNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
