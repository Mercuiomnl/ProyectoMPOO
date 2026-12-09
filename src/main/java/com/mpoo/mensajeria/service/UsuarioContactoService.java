package com.mpoo.mensajeria.service;

import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;
import com.mpoo.mensajeria.repository.UsuarioRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UsuarioContactoService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioContactoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = Objects.requireNonNull(
                usuarioRepository,
                "El repositorio no puede ser nulo."
        );
    }

    public Usuario registrarUsuario(
            String nombre,
            String nombreUsuario,
            String telefono) {

        String nombreUsuarioValidado = validarTexto(nombreUsuario, "El nombre de usuario es obligatorio.");
        String telefonoValidado = validarTexto(telefono, "El teléfono es obligatorio.");

        if (usuarioRepository.existeNombreUsuario(nombreUsuarioValidado)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado."
            );
        }

        if (usuarioRepository.existeTelefono(telefonoValidado)) {
            throw new IllegalArgumentException(
                    "El teléfono ya está registrado."
            );
        }

        Usuario usuario = new Usuario(
                usuarioRepository.generarId(),
                nombre,
                nombreUsuarioValidado,
                telefonoValidado
        );

        usuarioRepository.guardar(usuario);
        return usuario;
    }

    public Usuario buscarUsuarioPorId(long id) {
        return usuarioRepository.buscarPorId(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(
                        "No existe un usuario con el ID: " + id
                ));
    }

    public Usuario buscarUsuarioPorNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        return usuarioRepository.buscarPorNombreUsuario(nombreUsuario.trim())
                .orElseThrow(() -> new UsuarioNoEncontradoException(
                        "No existe el usuario: " + nombreUsuario
                ));
    }

    public List<Usuario> obtenerUsuarios() {
        return usuarioRepository.obtenerTodos();
    }

    public void agregarContacto(
            long idPropietario,
            long idContacto,
            String nombrePersonalizado) {

        Usuario propietario = buscarUsuarioPorId(idPropietario);
        Usuario usuarioContacto = buscarUsuarioPorId(idContacto);

        if (idPropietario == idContacto) {
            throw new ContactoInvalidoException(
                    "Un usuario no puede agregarse a sí mismo."
            );
        }

        if (propietario.buscarContacto(idContacto) != null) {
            throw new ContactoInvalidoException(
                    "El contacto ya está registrado en esta agenda."
            );
        }

        try {
            Contacto contacto = new Contacto(
                    usuarioContacto,
                    nombrePersonalizado
            );

            propietario.agregarContacto(contacto);

        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ContactoInvalidoException(
                    "No se pudo agregar el contacto: " + e.getMessage()
            );
        }
    }

    public void editarContacto(
            long idPropietario,
            long idContacto,
            String nuevoNombre) {

        Contacto contacto = buscarContacto(idPropietario, idContacto);

        try {
            contacto.setNombrePersonalizado(nuevoNombre);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ContactoInvalidoException(
                    "No se pudo editar el contacto: " + e.getMessage()
            );
        }
    }

    public void eliminarContacto(long idPropietario, long idContacto) {
        Usuario propietario = buscarUsuarioPorId(idPropietario);

        if (!propietario.eliminarContacto(idContacto)) {
            throw new ContactoInvalidoException(
                    "El contacto no existe en esta agenda."
            );
        }
    }

    public Contacto buscarContacto(long idPropietario, long idContacto) {
        Usuario propietario = buscarUsuarioPorId(idPropietario);
        Contacto contacto = propietario.buscarContacto(idContacto);

        if (contacto == null) {
            throw new ContactoInvalidoException(
                    "El contacto no existe en esta agenda."
            );
        }

        return contacto;
    }

    public void fijarContacto(long idPropietario, long idContacto) {
        buscarContacto(idPropietario, idContacto).fijar();
    }

    public void desfijarContacto(long idPropietario, long idContacto) {
        buscarContacto(idPropietario, idContacto).desfijar();
    }

    public void agregarGrupoContacto(
            long idPropietario,
            long idContacto,
            String nombreGrupo) {

        Contacto contacto = buscarContacto(idPropietario, idContacto);

        try {
            if (!contacto.agregarGrupo(nombreGrupo)) {
                throw new ContactoInvalidoException("El grupo ya existe en este contacto.");
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ContactoInvalidoException(
                    "No se pudo agregar el grupo: " + e.getMessage()
            );
        }
    }

    public void eliminarGrupoContacto(
            long idPropietario,
            long idContacto,
            String nombreGrupo) {

        Contacto contacto = buscarContacto(idPropietario, idContacto);

        if (!contacto.eliminarGrupo(nombreGrupo)) {
            throw new ContactoInvalidoException(
                    "El grupo no existe en este contacto."
            );
        }
    }

    public List<Contacto> obtenerContactos(long idPropietario) {
        Usuario propietario = buscarUsuarioPorId(idPropietario);
        return new ArrayList<>(propietario.getContactos());
    }

    private String validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }
}
