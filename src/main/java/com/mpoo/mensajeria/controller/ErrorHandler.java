package com.mpoo.mensajeria.controller;

import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;

public class ErrorHandler {

    public String manejarError(Exception excepcion) {
        if (excepcion instanceof UsuarioNoEncontradoException) {
            return "[ERROR - USUARIO NO ENCONTRADO] " + excepcion.getMessage();
        }
        if (excepcion instanceof ContactoInvalidoException) {
            return "[ERROR - CONTACTO INVÁLIDO] " + excepcion.getMessage();
        }
        if (excepcion instanceof OperacionNoPermitidaException) {
            return "[ERROR - OPERACIÓN NO PERMITIDA] " + excepcion.getMessage();
        }
        if (excepcion instanceof MensajeriaException) {
            return "[ERROR DE MENSAJERÍA] " + excepcion.getMessage();
        }
        if (excepcion instanceof IllegalArgumentException) {
            return "[ERROR DE VALIDACIÓN] " + excepcion.getMessage();
        }
        return "[ERROR INESPERADO] " + excepcion.getMessage();
    }

    public void imprimirError(Exception excepcion) {
        System.err.println(manejarError(excepcion));
    }
}
