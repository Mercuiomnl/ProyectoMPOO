package com.mpoo.mensajeria;

import com.mpoo.mensajeria.controller.ErrorHandler;
import com.mpoo.mensajeria.controller.MensajeriaController;
import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import java.util.List;
import java.util.Set;

public class ConsolaDemostracion {

    public static void main(String[] args) {
        UsuarioRepositoryMemoria usuarioRepository = new UsuarioRepositoryMemoria();
        ChatRepositoryMemoria chatRepository = new ChatRepositoryMemoria();
        UsuarioContactoService usuarioService = new UsuarioContactoService(usuarioRepository);
        ChatMensajeriaService chatService = new ChatMensajeriaService(chatRepository, usuarioRepository);
        MensajeriaController controller = new MensajeriaController(
                usuarioService,
                chatService,
                new ErrorHandler()
        );

        ejecutarDemostracion(controller);
    }

    private static void ejecutarDemostracion(MensajeriaController controller) {
        System.out.println("=== SISTEMA DE MENSAJERÍA MPOO INICIADO ===");
        try {
            Usuario dante = controller.registrarUsuario("Dante", "dante123", "5512345678");
            Usuario alex = controller.registrarUsuario("Alex", "alex456", "5587654321");
            Usuario sofia = controller.registrarUsuario("Sofía", "sofia789", "5599887766");

            controller.agregarContacto(dante.getId(), alex.getId(), "Alex UNAM");
            controller.fijarContacto(dante.getId(), alex.getId());

            Chat chatDirecto = controller.iniciarChatIndividual(dante.getId(), alex.getId());
            Mensaje mensaje = controller.enviarMensajeTexto(
                    chatDirecto.getId(),
                    dante.getId(),
                    "Hola Alex, ¿listo para la entrega de MPOO?"
            );
            controller.marcarMensajeComoLeido(chatDirecto.getId(), mensaje.getId(), alex.getId());

            GrupoChat grupo = controller.crearGrupo(
                    "Equipo MPOO",
                    dante.getId(),
                    Set.of(alex.getId(), sofia.getId())
            );
            controller.enviarMensajeTexto(grupo.getId(), sofia.getId(), "Ya subí mi rama al repositorio.");
            controller.enviarMensajeTexto(grupo.getId(), alex.getId(), "Perfecto, revisamos el flujo del proyecto.");

            List<Mensaje> mensajes = controller.consultarMensajesVisibles(grupo.getId(), dante.getId());
            System.out.println("Usuarios registrados: " + controller.listarUsuarios().size());
            System.out.println("Mensajes en '" + grupo.getNombreGrupo() + "': " + mensajes.size());
        } catch (MensajeriaException | IllegalArgumentException e) {
            controller.getErrorHandler().imprimirError(e);
        }
    }
}
