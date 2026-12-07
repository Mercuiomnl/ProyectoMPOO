
package com.mpoo.mensajeria.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Representa a un usuario dentro de la agenda de otro usuario.
 *
 * Permite personalizar su nombre, fijarlo y asignarlo
 * a diferentes grupos de contactos.
 *
 * @author Integrante 1
 */
public class Contacto {

    private final Usuario usuario;
    private String nombrePersonalizado;
    private boolean fijado;
    private final Set<String> grupos;

    /**
     * Construye un contacto asociado a un usuario registrado.
     *
     * @param usuario cuenta que se agregará a la agenda
     * @param nombrePersonalizado nombre con el que se identificará
     */
    public Contacto(Usuario usuario, String nombrePersonalizado) {

        this.usuario = Objects.requireNonNull(
            usuario, "El usuario no puede ser nulo."
        );

        this.nombrePersonalizado = validarNombre(nombrePersonalizado);
        this.fijado = false;
        this.grupos = new LinkedHashSet<>();
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "El nombre personalizado no puede estar vacío."
            );
        }

        return nombre.trim();
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNombrePersonalizado() {
        return nombrePersonalizado;
    }

    /**
     * Modifica el nombre con el que aparece el contacto en la agenda.
     *
     * @param nombrePersonalizado nuevo nombre
     */
    public void setNombrePersonalizado(String nombrePersonalizado) {
        this.nombrePersonalizado = validarNombre(nombrePersonalizado);
    }

    public boolean isFijado() {
        return fijado;
    }

    /**
     * Fija el contacto en la agenda.
     */
    public void fijar() {
        fijado = true;
    }

    /**
     * Quita el contacto de la sección de fijados.
     */
    public void desfijar() {
        fijado = false;
    }

    /**
     * Agrega el contacto a un grupo.
     *
     * @param grupo nombre del grupo
     * @return true si se agregó, false si ya existía
     */
    public boolean agregarGrupo(String grupo) {
        if (grupo == null || grupo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "El nombre del grupo no puede estar vacío."
            );
        }

        return grupos.add(grupo.trim());
    }

    /**
     * Elimina el contacto de un grupo.
     *
     * @param grupo nombre del grupo
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminarGrupo(String grupo) {
        if (grupo == null) {
            return false;
        }

        return grupos.remove(grupo.trim());
    }

    /**
     * Devuelve los grupos a los que pertenece el contacto.
     *
     * @return conjunto no modificable de grupos
     */
    public Set<String> getGrupos() {
        return Collections.unmodifiableSet(grupos);
    }

    @Override
    public String toString() {
        return "Contacto{" +
                "usuario=" + usuario.getNombreUsuario() +
                ", nombrePersonalizado='" + nombrePersonalizado + '\'' +
                ", fijado=" + fijado +
                ", grupos=" + grupos +
                '}';
    }
}
