
package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Usuario;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementación en memoria del repositorio de usuarios.
 *
 * @author Integrante 1
 */
public class UsuarioRepositoryMemoria implements UsuarioRepository {

    private final Map<Long, Usuario> usuariosPorId;
    private final Map<String, Usuario> usuariosPorNombre;
    private final Map<String, Usuario> usuariosPorTelefono;

    private final AtomicLong siguienteId;

    /**
     * Construye un repositorio vacío.
     */
    public UsuarioRepositoryMemoria() {
        usuariosPorId = new HashMap<>();
        usuariosPorNombre = new HashMap<>();
        usuariosPorTelefono = new HashMap<>();
        siguienteId = new AtomicLong(1);
    }

    @Override
    public void guardar(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }

        if (usuariosPorId.containsKey(usuario.getId())) {
            throw new IllegalArgumentException("El ID ya está registrado.");
        }

        if (existeNombreUsuario(usuario.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario ya está registrado.");
        }

        if (existeTelefono(usuario.getTelefono())) {
            throw new IllegalArgumentException("El teléfono ya está registrado.");
        }

        usuariosPorId.put(usuario.getId(), usuario);
        usuariosPorNombre.put(usuario.getNombreUsuario(), usuario);
        usuariosPorTelefono.put(usuario.getTelefono(), usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(long id) {
        return Optional.ofNullable(usuariosPorId.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return Optional.ofNullable(usuariosPorNombre.get(nombreUsuario));
    }

    @Override
    public Optional<Usuario> buscarPorTelefono(String telefono) {
        return Optional.ofNullable(usuariosPorTelefono.get(telefono));
    }

    @Override
    public List<Usuario> obtenerTodos() {
        return new ArrayList<>(usuariosPorId.values());
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) {
        return usuariosPorNombre.containsKey(nombreUsuario);
    }

    @Override
    public boolean existeTelefono(String telefono) {
        return usuariosPorTelefono.containsKey(telefono);
    }

    @Override
    public long generarId() {
        return siguienteId.getAndIncrement();
    }
}
