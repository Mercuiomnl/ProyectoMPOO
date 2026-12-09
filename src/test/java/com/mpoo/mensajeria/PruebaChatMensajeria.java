package com.mpoo.mensajeria;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.EstadoMensaje;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.MensajeImagen;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;

import java.util.List;
import java.util.Set;

public class PruebaChatMensajeria {

    public static void main(String[] args) {
        UsuarioRepositoryMemoria usuarioRepo = new UsuarioRepositoryMemoria();
        ChatRepositoryMemoria chatRepo = new ChatRepositoryMemoria();
        ChatMensajeriaService chatService = new ChatMensajeriaService(chatRepo, usuarioRepo);

        Usuario u1 = new Usuario(usuarioRepo.generarId(), "Dante", "dante123", "5512345678");
        Usuario u2 = new Usuario(usuarioRepo.generarId(), "Alex", "alex456", "5587654321");
        Usuario u3 = new Usuario(usuarioRepo.generarId(), "Sofía", "sofia789", "5599887766");
        usuarioRepo.guardar(u1);
        usuarioRepo.guardar(u2);
        usuarioRepo.guardar(u3);

        System.out.println("=== PRUEBAS DE SERVICIO DE CHAT Y MENSAJERÍA ===");

        // 1. Chat individual y mensajes polimórficos
        Chat chat = chatService.crearChatIndividual(u1.getId(), u2.getId());
        MensajeTexto m1 = chatService.enviarMensajeTexto(chat.getId(), u1.getId(), "Mensaje de prueba");
        MensajeImagen m2 = chatService.enviarMensajeImagen(chat.getId(), u2.getId(), "/img/foto.png", "PNG");
        verificar(chat.getMensajes().size() == 2, "Envío de texto e imagen");

        // 2. Estado de lectura
        chatService.marcarMensajeComoLeido(chat.getId(), m1.getId(), u2.getId());
        verificar(m1.getEstadosLectura().get(u2.getId()) == EstadoMensaje.LEIDO, "Marcar mensaje como leído");

        // 3. Eliminación lógica
        chatService.eliminarMensajeParaUsuario(chat.getId(), m1.getId(), u1.getId());
        List<Mensaje> visiblesU1 = chatService.consultarMensajesVisibles(chat.getId(), u1.getId());
        List<Mensaje> visiblesU2 = chatService.consultarMensajesVisibles(chat.getId(), u2.getId());
        verificar(visiblesU1.size() == 1 && visiblesU2.size() == 2, "Eliminación lógica individual");
        verificar(chat.getMensajes().size() == 2, "Conservación física en el chat");

        // 4. Grupo y permisos de administrador
        GrupoChat grupo = chatService.crearGrupoChat("Grupo MPOO", u1.getId(), Set.of(u2.getId()));
        try {
            chatService.agregarParticipanteGrupo(grupo.getId(), u2.getId(), u3.getId());
            throw new AssertionError("Debió fallar por falta de permisos de administrador");
        } catch (OperacionNoPermitidaException e) {
            verificar(true, "Bloqueo de acción administrativa a no-admin");
        }

        chatService.agregarParticipanteGrupo(grupo.getId(), u1.getId(), u3.getId());
        verificar(grupo.getParticipantes().contains(u3), "Administrador agrega participante");

        System.out.println("\n=== PRUEBAS DE SERVICIO FINALIZADAS ===");
    }

    private static void verificar(boolean condicion, String nombre) {
        if (!condicion) {
            throw new AssertionError("FALLO: " + nombre);
        }
        System.out.println("CORRECTO: " + nombre);
    }
}
