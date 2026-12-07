package com.mpoo.mensajeria.domain;

import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Representa una conversación grupal que hereda de {@link Chat}.
 * Incorpora nombre de grupo, creador y conjunto de administradores con control de permisos.
 */
public class GrupoChat extends Chat {

    private String nombreGrupo;
    private Set<Usuario> administradores;
    private Usuario creador;

    /**
     * Crea un chat grupal asignando al creador como participante inicial y administrador.
     *
     * @param id           identificador único del grupo
     * @param nombreGrupo  nombre del grupo (no vacío)
     * @param creador      usuario creador del grupo (no nulo)
     */
    public GrupoChat(long id, String nombreGrupo, Usuario creador) {
        super(id, crearConjuntoInicial(creador));
        validarNombreGrupo(nombreGrupo);
        this.nombreGrupo = nombreGrupo.trim();
        this.creador = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        this.administradores = new LinkedHashSet<>();
        this.administradores.add(this.creador);
    }

    /**
     * Crea el conjunto inicial de participantes con el creador del grupo.
     *
     * @param creador usuario creador
     * @return conjunto con el creador
     */
    private static Set<Usuario> crearConjuntoInicial(Usuario creador) {
        Usuario u = Objects.requireNonNull(creador, "El creador del grupo no puede ser nulo.");
        Set<Usuario> inicial = new LinkedHashSet<>();
        inicial.add(u);
        return inicial;
    }

    /**
     * Valida que el nombre del grupo no sea nulo ni esté vacío.
     *
     * @param nombreGrupo nombre del grupo
     */
    private void validarNombreGrupo(String nombreGrupo) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            throw new IllegalArgumentException("El nombre del grupo no puede estar vacío.");
        }
    }

    /**
     * Devuelve el nombre del grupo.
     *
     * @return nombre del grupo
     */
    public String getNombreGrupo() {
        return nombreGrupo;
    }

    /**
     * Devuelve una vista no modificable de los administradores del grupo.
     *
     * @return conjunto inmodificable de administradores
     */
    public Set<Usuario> getAdministradores() {
        return Collections.unmodifiableSet(administradores);
    }

    /**
     * Devuelve el usuario que creó el grupo.
     *
     * @return creador del grupo
     */
    public Usuario getCreador() {
        return creador;
    }

    /**
     * Indica si el usuario con el ID dado es administrador del grupo.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si es administrador
     */
    public boolean esAdministrador(long idUsuario) {
        return administradores.stream().anyMatch(admin -> admin.getId() == idUsuario);
    }

    /**
     * Verifica que el solicitante sea administrador del grupo antes de ejecutar
     * una acción administrativa.
     *
     * @param solicitante usuario que solicita la operación
     */
    public void validarPermisoAdministrador(Usuario solicitante) {
        Objects.requireNonNull(solicitante, "El usuario solicitante no puede ser nulo.");
        if (!esAdministrador(solicitante.getId())) {
            throw new OperacionNoPermitidaException(
                    "Solo los administradores del grupo pueden realizar esta operación."
            );
        }
    }

    /**
     * Renombra el grupo si el nombre es válido.
     *
     * @param nuevoNombre nuevo nombre del grupo
     */
    public void renombrarGrupo(String nuevoNombre) {
        validarNombreGrupo(nuevoNombre);
        this.nombreGrupo = nuevoNombre.trim();
    }

    /**
     * Promueve a un participante existente al rol de administrador.
     *
     * @param usuario participante a promover
     */
    public void promoverAdministrador(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo.");
        if (!esParticipante(usuario.getId())) {
            throw new OperacionNoPermitidaException(
                    "Solo un participante del grupo puede ser administrador."
            );
        }
        administradores.add(usuario);
    }

    /**
     * Agrega un nuevo participante al grupo.
     *
     * @param usuario usuario a incorporar al grupo
     */
    @Override
    public void agregarParticipante(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario a agregar no puede ser nulo.");
        obtenerParticipantesInternos().add(usuario);
    }

    /**
     * Elimina un participante del grupo y revoca su rol administrativo si lo tuviera.
     *
     * @param usuario usuario a retirar del grupo
     */
    @Override
    public void eliminarParticipante(Usuario usuario) {
        Objects.requireNonNull(usuario, "El usuario a eliminar no puede ser nulo.");
        if (usuario.getId() == creador.getId()) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar al creador del grupo."
            );
        }
        obtenerParticipantesInternos().removeIf(p -> p.getId() == usuario.getId());
        administradores.removeIf(a -> a.getId() == usuario.getId());
    }
}