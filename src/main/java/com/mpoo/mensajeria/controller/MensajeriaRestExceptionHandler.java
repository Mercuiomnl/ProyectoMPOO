package com.mpoo.mensajeria.controller;

import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MensajeriaRestExceptionHandler {

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> usuarioNoEncontrado(UsuarioNoEncontradoException e) {
        return error(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO", e.getMessage());
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> operacionNoPermitida(OperacionNoPermitidaException e) {
        return error(HttpStatus.FORBIDDEN, "OPERACION_NO_PERMITIDA", e.getMessage());
    }

    @ExceptionHandler(ContactoInvalidoException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> contactoInvalido(ContactoInvalidoException e) {
        return error(HttpStatus.BAD_REQUEST, "CONTACTO_INVALIDO", e.getMessage());
    }

    @ExceptionHandler(MensajeriaException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> errorMensajeria(MensajeriaException e) {
        return error(HttpStatus.BAD_REQUEST, "MENSAJERIA_INVALIDA", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> argumentoInvalido(IllegalArgumentException e) {
        return error(HttpStatus.BAD_REQUEST, "ARGUMENTO_INVALIDO", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiDtos.ErrorResponse> solicitudInvalida(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String mensaje = fieldError == null
                ? "La solicitud contiene datos inválidos."
                : fieldError.getField() + ": " + fieldError.getDefaultMessage();
        return error(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", mensaje);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ApiDtos.ErrorResponse> solicitudMalFormada(Exception e) {
        return error(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", "La solicitud está incompleta o mal formada.");
    }

    private ResponseEntity<ApiDtos.ErrorResponse> error(HttpStatus status, String codigo, String mensaje) {
        return ResponseEntity.status(status).body(new ApiDtos.ErrorResponse(codigo, mensaje));
    }
}
