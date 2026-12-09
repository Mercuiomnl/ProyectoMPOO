package com.mpoo.mensajeria.domain;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Clase abstracta base que modela un mensaje dentro del sistema de mensajería.
 * Centraliza el remitente, la fecha de envío, el estado de lectura por usuario
 * y la eliminación lógica por usuario sin borrar físicamente el registro.
 */
public abstract class Mensaje {

    private long id;
    private Usuario remitente;
    private LocalDateTime fechaEnvio;
    private Map<Long, EstadoMensaje> estadosLectura;
    private Set<Long> usuariosQueEliminaron;

    /**
     * Construye un mensaje base inicializando su fecha de envío y colecciones de control.
     *
     * @param id        identificador único del mensaje dentro de su espacio de IDs
     * @param remitente usuario que envía el mensaje (no nulo)
     */
    protected Mensaje(long id, Usuario remitente) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del mensaje debe ser positivo.");
        }
        this.id = id;
        this.remitente = Objects.requireNonNull(remitente, "El remitente no puede ser nulo.");
        this.fechaEnvio = LocalDateTime.now();
        this.estadosLectura = new HashMap<>();
        this.usuariosQueEliminaron = new HashSet<>();
    }

    /**
     * Devuelve el identificador único del mensaje.
     *
     * @return ID del mensaje
     */
    public long getId() {
        return id;
    }

    /**
     * Devuelve el usuario remitente del mensaje.
     *
     * @return remitente del mensaje
     */
    public Usuario getRemitente() {
        return remitente;
    }

    /**
     * Devuelve la fecha y hora en que se envió el mensaje.
     *
     * @return fecha de envío
     */
    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    /**
     * Devuelve una vista no modificable del mapa de estados de lectura por ID de usuario.
     *
     * @return mapa inmodificable de estados de lectura
     */
    public Map<Long, EstadoMensaje> getEstadosLectura() {
        return Collections.unmodifiableMap(estadosLectura);
    }

    /**
     * Devuelve una vista no modificable de los IDs de usuarios que eliminaron el mensaje.
     *
     * @return conjunto inmodificable de IDs de usuarios que eliminaron el mensaje
     */
    public Set<Long> getUsuariosQueEliminaron() {
        return Collections.unmodifiableSet(usuariosQueEliminaron);
    }

    /**
     * Registra un destinatario inicial con estado {@link EstadoMensaje#NO_LEIDO}
     * si aún no tiene estado asignado.
     *
     * @param idUsuario identificador del destinatario
     */
    public void registrarDestinatario(long idUsuario) {
        estadosLectura.putIfAbsent(idUsuario, EstadoMensaje.NO_LEIDO);
    }

    /**
     * Marca el mensaje como {@link EstadoMensaje#LEIDO} para un usuario específico.
     *
     * @param idUsuario identificador del usuario que leyó el mensaje
     */
    public void marcarComoLeido(long idUsuario) {
        estadosLectura.put(idUsuario, EstadoMensaje.LEIDO);
    }

    /**
     * Consulta el estado de lectura actual del mensaje para un usuario.
     *
     * @param idUsuario identificador del usuario consultado
     * @return estado de lectura del usuario (por defecto {@link EstadoMensaje#NO_LEIDO})
     */
    public EstadoMensaje obtenerEstadoLectura(long idUsuario) {
        return estadosLectura.getOrDefault(idUsuario, EstadoMensaje.NO_LEIDO);
    }

    /**
     * Realiza una eliminación lógica del mensaje únicamente para el usuario indicado,
     * conservando el mensaje dentro del historial del chat.
     *
     * @param idUsuario identificador del usuario que elimina el mensaje para sí mismo
     */
    public void eliminarParaUsuario(long idUsuario) {
        usuariosQueEliminaron.add(idUsuario);
    }

    /**
     * Indica si el mensaje fue eliminado lógicamente para el usuario especificado.
     *
     * @param idUsuario identificador del usuario a consultar
     * @return {@code true} si el usuario eliminó el mensaje, {@code false} en caso contrario
     */
    public boolean estaEliminadoPara(long idUsuario) {
        return usuariosQueEliminaron.contains(idUsuario);
    }

    /**
     * Obtiene una representación descriptiva del contenido según el tipo concreto de mensaje.
     *
     * @return descripción polimórfica del contenido del mensaje
     */
    public abstract String obtenerResumenContenido();
}