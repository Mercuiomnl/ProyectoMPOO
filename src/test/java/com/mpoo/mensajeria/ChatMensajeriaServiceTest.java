package com.mpoo.mensajeria;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatMensajeriaServiceTest {

    private UsuarioContactoService usuarioService;
    private ChatMensajeriaService chatService;
    private long siguienteTelefono;

    @BeforeEach
    void setUp() {
        UsuarioRepositoryMemoria usuarioRepository = new UsuarioRepositoryMemoria();
        usuarioService = new UsuarioContactoService(usuarioRepository);
        chatService = new ChatMensajeriaService(new ChatRepositoryMemoria(), usuarioRepository);
        siguienteTelefono = 1_000_000_000L;
    }

    @Test
    void rechazaInteraccionesEnChatsInactivos() {
        Usuario emisor = crearUsuario();
        Usuario receptor = crearUsuario();
        Chat chat = chatService.crearChatIndividual(emisor.getId(), receptor.getId());
        MensajeTexto mensaje = chatService.enviarMensajeTexto(chat.getId(), emisor.getId(), "Hola");
        chat.setActivo(false);

        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.enviarMensajeTexto(chat.getId(), emisor.getId(), "Otro"));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.marcarMensajeComoLeido(chat.getId(), mensaje.getId(), receptor.getId()));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.eliminarMensajeParaUsuario(chat.getId(), mensaje.getId(), receptor.getId()));
    }

    @Test
    void soloElDestinatarioPuedeMarcarUnMensajeComoLeido() {
        Usuario emisor = crearUsuario();
        Usuario receptor = crearUsuario();
        Usuario externo = crearUsuario();
        Chat chat = chatService.crearChatIndividual(emisor.getId(), receptor.getId());
        MensajeTexto mensaje = chatService.enviarMensajeTexto(chat.getId(), emisor.getId(), "Hola");

        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.marcarMensajeComoLeido(chat.getId(), mensaje.getId(), emisor.getId()));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.marcarMensajeComoLeido(chat.getId(), mensaje.getId(), externo.getId()));

        chatService.marcarMensajeComoLeido(chat.getId(), mensaje.getId(), receptor.getId());
        assertTrue(mensaje.getEstadosLectura().containsKey(receptor.getId()));
    }

    @Test
    void rechazaIdsDeMensajeDuplicadosEnElMismoChat() {
        Usuario emisor = crearUsuario();
        Usuario receptor = crearUsuario();
        Chat chat = chatService.crearChatIndividual(emisor.getId(), receptor.getId());
        MensajeTexto mensaje = chatService.enviarMensajeTexto(chat.getId(), emisor.getId(), "Primero");

        assertThrows(OperacionNoPermitidaException.class,
                () -> chat.agregarMensaje(new MensajeTexto(mensaje.getId(), emisor, "Duplicado")));
        assertEquals(1, chat.getMensajes().size());
    }

    @Test
    void operacionesDeGrupoRequierenAdministradorYRechazanDuplicados() {
        Usuario creador = crearUsuario();
        Usuario participante = crearUsuario();
        Usuario nuevo = crearUsuario();
        Usuario ajeno = crearUsuario();
        GrupoChat grupo = chatService.crearGrupoChat(
                "Equipo",
                creador.getId(),
                Set.of(participante.getId())
        );

        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.agregarParticipanteGrupo(
                        grupo.getId(), participante.getId(), nuevo.getId()
                ));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.eliminarParticipanteGrupo(
                        grupo.getId(), participante.getId(), nuevo.getId()
                ));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.promoverAdministradorGrupo(
                        grupo.getId(), participante.getId(), nuevo.getId()
                ));
        chatService.agregarParticipanteGrupo(grupo.getId(), creador.getId(), nuevo.getId());
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.agregarParticipanteGrupo(
                        grupo.getId(), creador.getId(), nuevo.getId()
                ));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.eliminarParticipanteGrupo(
                        grupo.getId(), creador.getId(), ajeno.getId()
                ));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.promoverAdministradorGrupo(
                        grupo.getId(), creador.getId(), ajeno.getId()
                ));

        chatService.promoverAdministradorGrupo(grupo.getId(), creador.getId(), participante.getId());
        assertTrue(grupo.esAdministrador(participante.getId()));
        assertThrows(OperacionNoPermitidaException.class,
                () -> chatService.promoverAdministradorGrupo(
                        grupo.getId(), creador.getId(), participante.getId()
                ));
        chatService.eliminarParticipanteGrupo(grupo.getId(), creador.getId(), nuevo.getId());
        assertFalse(grupo.esParticipante(nuevo.getId()));
    }

    private Usuario crearUsuario() {
        long id = siguienteTelefono++;
        return usuarioService.registrarUsuario("Usuario " + id, "usuario" + id, Long.toString(id));
    }
}
