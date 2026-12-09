package com.mpoo.mensajeria.domain;

import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Chat {

    private static final int MAX_PARTICIPANTES_INDIVIDUAL = 2;

    private long id;
    private Set<Usuario> participantes;
    private List<Mensaje> mensajes;
    private LocalDateTime fechaCreacion;
    private boolean activo;

    public Chat(long id, Usuario participanteA, Usuario participanteB) {
        this.id = validarId(id);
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

    public Chat(long id, Set<Usuario> participantes, LocalDateTime fechaCreacion) {
        this.id = validarId(id);
        Set<Usuario> copia = new LinkedHashSet<>(
                Objects.requireNonNull(participantes, "Los participantes no pueden ser nulos.")
        );
        if (copia.size() != MAX_PARTICIPANTES_INDIVIDUAL) {
            throw new OperacionNoPermitidaException(
                    "Un chat individual debe tener exactamente dos participantes distintos."
            );
        }
        if (copia.contains(null)) {
            throw new IllegalArgumentException("Los participantes no pueden contener valores nulos.");
        }
        this.participantes = copia;
        this.mensajes = new ArrayList<>();
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.activo = true;
    }

    protected Chat(long id, Set<Usuario> participantes) {
        this(id, participantes, LocalDateTime.now());
    }

    protected Chat(long id, Set<Usuario> participantes, LocalDateTime fechaCreacion, boolean esGrupo) {
        this.id = validarId(id);
        this.participantes = new LinkedHashSet<>(
                Objects.requireNonNull(participantes, "Los participantes no pueden ser nulos.")
        );
        if (this.participantes.contains(null)) {
            throw new IllegalArgumentException("Los participantes no pueden contener valores nulos.");
        }
        if (!esGrupo && this.participantes.size() != MAX_PARTICIPANTES_INDIVIDUAL) {
            throw new OperacionNoPermitidaException(
                    "Un chat individual debe tener exactamente dos participantes distintos."
            );
        }
        this.mensajes = new ArrayList<>();
        this.fechaCreacion = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.activo = true;
    }

    public long getId() {
        return id;
    }

    public Set<Usuario> getParticipantes() {
        return Collections.unmodifiableSet(participantes);
    }

    public List<Mensaje> getMensajes() {
        return Collections.unmodifiableList(mensajes);
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void validarActivo() {
        if (!activo) {
            throw new OperacionNoPermitidaException("La conversación no se encuentra activa.");
        }
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean esParticipante(long idUsuario) {
        return participantes.stream().anyMatch(u -> u.getId() == idUsuario);
    }

    public void agregarParticipante(Usuario usuario) {
        if (participantes.size() >= MAX_PARTICIPANTES_INDIVIDUAL) {
            throw new OperacionNoPermitidaException(
                    "Un chat individual no permite agregar más participantes."
            );
        }
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        participantes.add(usuario);
    }

    public void eliminarParticipante(Usuario usuario) {
        throw new OperacionNoPermitidaException(
                "No se pueden eliminar participantes de un chat individual."
        );
    }

    public void agregarMensaje(Mensaje mensaje) {
        Objects.requireNonNull(mensaje, "El mensaje no puede ser nulo.");
        validarInteraccionPermitida(mensaje.getRemitente());
        if (mensajes.stream().anyMatch(guardado -> guardado.getId() == mensaje.getId())) {
            throw new OperacionNoPermitidaException(
                    "Ya existe un mensaje con ID " + mensaje.getId() + " en esta conversación."
            );
        }

        long idRemitente = mensaje.getRemitente().getId();
        for (Usuario participante : participantes) {
            if (participante.getId() != idRemitente) {
                mensaje.registrarDestinatario(participante.getId());
            }
        }
        mensajes.add(mensaje);
    }

    protected void validarInteraccionPermitida(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        validarActivo();
        if (!esParticipante(usuario.getId())) {
            throw new OperacionNoPermitidaException(
                    "El usuario no pertenece a esta conversación."
            );
        }
    }

    protected Set<Usuario> obtenerParticipantesInternos() {
        return participantes;
    }

    private static long validarId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del chat debe ser positivo.");
        }
        return id;
    }
}