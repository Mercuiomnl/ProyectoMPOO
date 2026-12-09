package com.mpoo.mensajeria.domain;

import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Representa una conversación individual (dos participantes) dentro del sistema.
 * Administra participantes, historial de mensajes, fecha de creación y estado activo.
 */
public class Chat {

    private static final int MAX_PARTICIPANTES_INDIVIDUAL = 2;

    private long id;
    private Set<Usuario> participantes;
    private List<Mensaje> mensajes;
    private LocalDateTime fechaCreacion;
    private boolean activo;

    /**
     * Crea una conversación individual entre dos usuarios registrados.
     *
     * @param id            identificador único del chat
     * @param participanteA primer usuario del chat
     * @param participanteB segundo usuario del chat (distinto del primero)
     */
    public Chat(long id, Usuario participanteA, Usuario participanteB) {
        this.id = id;
        this.participantes = new LinkedHashSet<>();
        this.mensajes = new ArrayList<>();
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;

        Usuario u1 = Objects.requireNonNull(participanteA, "El primer participante no puede ser nulo.");
        Usuario u2 = Objects.requireNonNull(participanteB, "El segundo participante no puede ser nulo.");

        if (u1.getId() == u2.getId()) {
            throw new OperacionNoPermitidaException("Un chat individual requiere dos usuarios distintos.");
        }

        this.participantes.add(u1);
        this.participantes.add(u2);
    }

    /**
     * Constructor protegido para subclases como {@link GrupoChat}.
     *
     * @param id           identificador único del chat
     * @param participantes conjunto inicial de participantes válidos
     */
    protected Chat(long id, Set<Usuario> participantes) {
        this.id = id;
        this.participantes = new LinkedHashSet<>(
                Objects.requireNonNull(participantes, "Los participantes no pueden ser nulos.")
        );
        this.mensajes = new ArrayList<>();
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
    }

    /**
     * Devuelve el identificador único del chat.
     *
     * @return ID del chat
     */
    public long getId() {
        return id;
    }

    /**
     * Devuelve una vista no modificable de los participantes del chat.
     *
     * @return conjunto inmodificable de participantes
     */
    public Set<Usuario> getParticipantes() {
        return Collections.unmodifiableSet(participantes);
    }

    /**
     * Devuelve una vista no modificable del historial de mensajes en orden cronológico.
     *
     * @return lista inmodificable de mensajes
     */
    public List<Mensaje> getMensajes() {
        return Collections.unmodifiableList(mensajes);
    }

    /**
     * Devuelve la fecha y hora en que se creó la conversación.
     *
     * @return fecha de creación
     */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Indica si la conversación se encuentra activa.
     *
     * @return {@code true} si está activo, {@code false} en caso contrario
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Cambia el estado de actividad del chat.
     *
     * @param activo nuevo estado activo/inactivo
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Verifica si el usuario con el ID indicado forma parte de la conversación.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si participa en el chat
     */
    public boolean esParticipante(long idUsuario) {
        return participantes.stream().anyMatch(u -> u.getId() == idUsuario);
    }

    /**
     * En un chat individual no se permite agregar más participantes.
     *
     * @param usuario usuario que se intenta agregar
     */
    public void agregarParticipante(Usuario usuario) {
        if (participantes.size() >= MAX_PARTICIPANTES_INDIVIDUAL) {
            throw new OperacionNoPermitidaException(
                    "Un chat individual no permite agregar más participantes."
            );
        }
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        participantes.add(usuario);
    }

    /**
     * En un chat individual no se permite eliminar participantes para mantener la conversación 1 a 1.
     *
     * @param usuario usuario que se intenta eliminar
     */
    public void eliminarParticipante(Usuario usuario) {
        throw new OperacionNoPermitidaException(
                "No se pueden eliminar participantes de un chat individual."
        );
    }

    /**
     * Agrega un mensaje al chat validando que el chat esté activo y que el remitente sea participante.
     * Inicializa los estados de lectura en {@link EstadoMensaje#NO_LEIDO} para los demás participantes.
     *
     * @param mensaje mensaje a agregar (no nulo)
     */
    public void agregarMensaje(Mensaje mensaje) {
        Objects.requireNonNull(mensaje, "El mensaje no puede ser nulo.");
        validarInteraccionPermitida(mensaje.getRemitente());

        long idRemitente = mensaje.getRemitente().getId();
        for (Usuario participante : participantes) {
            if (participante.getId() != idRemitente) {
                mensaje.registrarDestinatario(participante.getId());
            }
        }
        mensajes.add(mensaje);
    }

    /**
     * Valida que el chat esté activo y que el usuario pertenezca a la conversación.
     *
     * @param usuario usuario que intenta interactuar con el chat
     */
    protected void validarInteraccionPermitida(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        if (!activo) {
            throw new OperacionNoPermitidaException("La conversación no se encuentra activa.");
        }
        if (!esParticipante(usuario.getId())) {
            throw new OperacionNoPermitidaException(
                    "El usuario no pertenece a esta conversación."
            );
        }
    }

    /**
     * Permite a subclases acceder directamente al conjunto mutable de participantes.
     *
     * @return conjunto mutable de participantes
     */
    protected Set<Usuario> obtenerParticipantesInternos() {
        return participantes;
    }
}