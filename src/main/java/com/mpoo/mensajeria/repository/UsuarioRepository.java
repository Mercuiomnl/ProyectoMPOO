
package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Usuario;
import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones para almacenar y consultar usuarios.
 *
 * @author Integrante 1
 */
public interface UsuarioRepository {

    /**
     * Guarda un usuario en el repositorio.
     *
     * @param usuario usuario que se desea guardar
     */
    void guardar(Usuario usuario);

    /**
     * Busca un usuario mediante su ID.
     *
     * @param id identificador del usuario
     * @return usuario encontrado, o vacío si no existe
     */
    Optional<Usuario> buscarPorId(long id);

    /**
     * Busca un usuario mediante su nombre de usuario.
     *
     * @param nombreUsuario nombre de usuario que se desea buscar
     * @return usuario encontrado, o vacío si no existe
     */
    Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario);

    /**
     * Busca un usuario mediante su número telefónico.
     *
     * @param telefono número telefónico que se desea buscar
     * @return usuario encontrado, o vacío si no existe
     */
    Optional<Usuario> buscarPorTelefono(String telefono);

    /**
     * Obtiene todos los usuarios registrados.
     *
     * @return lista de usuarios
     */
    List<Usuario> obtenerTodos();

    /**
     * Comprueba si un nombre de usuario ya está registrado.
     *
     * @param nombreUsuario nombre de usuario que se desea comprobar
     * @return true si ya existe
     */
    boolean existeNombreUsuario(String nombreUsuario);

    /**
     * Comprueba si un teléfono ya está registrado.
     *
     * @param telefono número telefónico que se desea comprobar
     * @return true si ya existe
     */
    boolean existeTelefono(String telefono);

    /**
     * Genera un nuevo identificador para un usuario.
     *
     * @return identificador generado
     */
    long generarId();
}
