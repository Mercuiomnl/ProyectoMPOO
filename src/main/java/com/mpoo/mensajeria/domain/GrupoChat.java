package com.mpoo.mensajeria.domain;

import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class GrupoChat extends Chat {

    private String nombreGrupo;
    private Set<Usuario> administradores;
    private Usuario creador;

    public GrupoChat(long id, String nombreGrupo, Usuario creador) {
        super(id, crearConjuntoInicial(creador), LocalDateTime.now(), true);
        validarNombreGrupo(nombreGrupo);
        this.nombreGrupo = nombreGrupo.trim();
        this.creador = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        this.administradores = new LinkedHashSet<>();
        this.administradores.add(this.creador);
    }

    public GrupoChat(
            long id,
            String nombreGrupo,
            Usuario creador,
            Set<Usuario> participantes,
            LocalDateTime fechaCreacion) {
        super(id, combinarConCreador(creador, participantes), fechaCreacion, true);
        validarNombreGrupo(nombreGrupo);
        this.nombreGrupo = nombreGrupo.trim();
        this.creador = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        this.administradores = new LinkedHashSet<>();
        this.administradores.add(this.creador);
    }

    private static Set<Usuario> crearConjuntoInicial(Usuario creador) {
        Usuario u = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        Set<Usuario> inicial = new LinkedHashSet<>();
        inicial.add(u);
        return inicial;
    }

    private static Set<Usuario> combinarConCreador(Usuario creador, Set<Usuario> participantes) {
        Usuario u = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        Set<Usuario> combinados = new LinkedHashSet<>();
        combinados.add(u);
        if (participantes != null) {
            combinados.addAll(participantes);
        }
        return combinados;
    }

    private void validarNombreGrupo(String nombreGrupo) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            throw new IllegalArgumentException("El nombre del grupo no puede estar vacío.");
        }
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public Set<Usuario> getAdministradores() {
        return Collections.unmodifiableSet(administradores);
    }

    public Usuario getCreador() {
        return creador;
    }

    public boolean esAdministrador(long idUsuario) {
        return administradores.stream().anyMatch(admin -> admin.getId() == idUsuario);
    }

    public void validarPermisoAdministrador(Usuario solicitante) {
        Objects.requireNonNull(solicitante, "El usuario solicitante no puede ser nulo.");
        if (!esAdministrador(solicitante.getId())) {
            throw new OperacionNoPermitidaException(
                    "Solo los administradores del grupo pueden realizar esta operación."
            );
        }
    }

    public void renombrarGrupo(String nuevoNombre) {
        validarActivo();
        validarNombreGrupo(nuevoNombre);
        this.nombreGrupo = nuevoNombre.trim();
    }

    public void promoverAdministrador(Usuario usuario) {
        validarActivo();
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        if (!esParticipante(usuario.getId())) {
            throw new OperacionNoPermitidaException(
                    "Solo un participante del grupo puede ser administrador."
            );
        }
        if (!administradores.add(usuario)) {
            throw new OperacionNoPermitidaException(
                    "El usuario ya cuenta con permisos de administrador."
            );
        }
    }

    @Override
    public void agregarParticipante(Usuario usuario) {
        validarActivo();
        Objects.requireNonNull(usuario, "El usuario a agregar no puede ser nulo.");
        if (!obtenerParticipantesInternos().add(usuario)) {
            throw new OperacionNoPermitidaException(
                    "El usuario ya pertenece al grupo."
            );
        }
    }

    @Override
    public void eliminarParticipante(Usuario usuario) {
        validarActivo();
        Objects.requireNonNull(usuario, "El usuario a eliminar no puede ser nulo.");
        if (usuario.getId() == creador.getId()) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar al creador del grupo."
            );
        }
        if (!obtenerParticipantesInternos().removeIf(p -> p.getId() == usuario.getId())) {
            throw new OperacionNoPermitidaException("El usuario no pertenece al grupo.");
        }
        administradores.removeIf(a -> a.getId() == usuario.getId());
    }
}