
package com.mpoo.mensajeria.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa a un usuario registrado en el sistema de mensajería.
 *
 * Cada usuario cuenta con un identificador único, información personal
 * y una lista de contactos administrada de manera independiente.
 *
 * @author Integrante 1
 */
public class Usuario {

    private final long id;
    private final String nombre;
    private final String nombreUsuario;
    private final String telefono;
    private final List<Contacto> contactos;

    /**
     * Construye un usuario con sus datos de identificación.
     *
     * @param id identificador único del usuario
     * @param nombre nombre real del usuario
     * @param nombreUsuario nombre de usuario único
     * @param telefono número telefónico
     */
    public Usuario(long id, String nombre,
                   String nombreUsuario, String telefono) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID debe ser positivo."
            );
        }

        this.id = id;
        this.nombre = validarTexto(nombre, "nombre");
        this.nombreUsuario = validarTexto(
            nombreUsuario, "nombre de usuario"
        );
        this.telefono = validarTexto(telefono, "teléfono");
        this.contactos = new ArrayList<>();
    }

    private String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "El " + campo + " no puede estar vacío."
            );
        }

        return valor.trim();
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getTelefono() {
        return telefono;
    }

    /**
     * Devuelve una vista no modificable de los contactos.
     *
     * @return lista de contactos del usuario
     */
    public List<Contacto> getContactos() {
        return Collections.unmodifiableList(contactos);
    }

    /**
     * Agrega un contacto a la agenda del usuario.
     *
     * @param contacto contacto que se desea agregar
     */
    public void agregarContacto(Contacto contacto) {
        Objects.requireNonNull(
            contacto, "El contacto no puede ser nulo."
        );

        long idContacto = contacto.getUsuario().getId();

        if (this.id == idContacto) {
            throw new IllegalArgumentException(
                "Un usuario no puede agregarse a sí mismo."
            );
        }

        for (Contacto existente : contactos) {
            if (existente.getUsuario().getId() == idContacto) {
                throw new IllegalArgumentException(
                    "El usuario ya existe en la agenda."
                );
            }
        }

        contactos.add(contacto);
    }

    /**
     * Elimina un contacto mediante el ID de su usuario.
     *
     * @param idUsuario identificador del usuario que se desea eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminarContacto(long idUsuario) {
        return contactos.removeIf(
            contacto -> contacto.getUsuario().getId() == idUsuario
        );
    }

    /**
     * Busca un contacto mediante el ID de su usuario.
     *
     * @param idUsuario identificador que se desea consultar
     * @return contacto encontrado o null si no existe
     */
    public Contacto buscarContacto(long idUsuario) {
        for (Contacto contacto : contactos) {
            if (contacto.getUsuario().getId() == idUsuario) {
                return contacto;
            }
        }

        return null;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Usuario)) {
            return false;
        }

        Usuario otro = (Usuario) objeto;

        return id == otro.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                ", telefono='" + telefono + '\'' +
                '}';
    }
}
