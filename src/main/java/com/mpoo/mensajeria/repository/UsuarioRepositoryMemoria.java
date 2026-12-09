
package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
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
        usuariosPorId = new ConcurrentHashMap<>();
        usuariosPorNombre = new ConcurrentHashMap<>();
        usuariosPorTelefono = new ConcurrentHashMap<>();
        siguienteId = new AtomicLong(1);
    }

    @Override
    public synchronized void guardar(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }
        if (usuario.getId() == Long.MAX_VALUE) {
            throw new IllegalArgumentException("El ID del usuario excede el rango permitido.");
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
        siguienteId.updateAndGet(actual -> Math.max(actual, usuario.getId() + 1));
    }

    @Override
    public Optional<Usuario> buscarPorId(long id) {
        return Optional.ofNullable(usuariosPorId.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return Optional.ofNullable(usuariosPorNombre.get(validarBusqueda(nombreUsuario, "nombre de usuario")));
    }

    @Override
    public Optional<Usuario> buscarPorTelefono(String telefono) {
        return Optional.ofNullable(usuariosPorTelefono.get(validarBusqueda(telefono, "teléfono")));
    }

    @Override
    public List<Usuario> obtenerTodos() {
        return new ArrayList<>(usuariosPorId.values());
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) {
        return usuariosPorNombre.containsKey(validarBusqueda(nombreUsuario, "nombre de usuario"));
    }

    @Override
    public boolean existeTelefono(String telefono) {
        return usuariosPorTelefono.containsKey(validarBusqueda(telefono, "teléfono"));
    }

    @Override
    public long generarId() {
        return siguienteId.getAndIncrement();
    }

    private String validarBusqueda(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El " + campo + " es obligatorio.");
        }
        return valor.trim();
    }
}
