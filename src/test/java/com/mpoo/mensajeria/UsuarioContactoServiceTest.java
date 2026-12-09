package com.mpoo.mensajeria;

import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UsuarioContactoServiceTest {

    private UsuarioContactoService usuarioService;
    private long siguienteTelefono;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioContactoService(new UsuarioRepositoryMemoria());
        siguienteTelefono = 1_000_000_000L;
    }

    @Test
    void rechazaCamposVaciosYDatosDuplicadosNormalizados() {
        usuarioService.registrarUsuario("Nombre", "usuario", "5512345678");

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario("Otro", " usuario ", "5512345679"));
        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario("Otro", "usuario2", " 5512345678 "));
        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(" ", "usuario3", "5512345680"));
    }

    @Test
    void normalizaBusquedaYRechazaUsuariosInexistentes() {
        Usuario usuario = usuarioService.registrarUsuario("Nombre", "usuario", "5512345678");

        assertEquals(usuario, usuarioService.buscarUsuarioPorNombreUsuario(" usuario "));
        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.buscarUsuarioPorNombreUsuario(" "));
        assertThrows(UsuarioNoEncontradoException.class,
                () -> usuarioService.buscarUsuarioPorId(999));
    }

    @Test
    void rechazaContactosYGruposDuplicados() {
        Usuario propietario = crearUsuario();
        Usuario contacto = crearUsuario();
        usuarioService.agregarContacto(propietario.getId(), contacto.getId(), "Contacto");

        assertThrows(ContactoInvalidoException.class,
                () -> usuarioService.agregarContacto(propietario.getId(), contacto.getId(), "Otro"));
        usuarioService.agregarGrupoContacto(propietario.getId(), contacto.getId(), "Amigos");
        assertThrows(ContactoInvalidoException.class,
                () -> usuarioService.agregarGrupoContacto(propietario.getId(), contacto.getId(), " Amigos "));
    }

    private Usuario crearUsuario() {
        long id = siguienteTelefono++;
        return usuarioService.registrarUsuario("Usuario " + id, "usuario" + id, Long.toString(id));
    }
}
