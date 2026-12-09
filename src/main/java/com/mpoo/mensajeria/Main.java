package com.mpoo.mensajeria;

import com.mpoo.mensajeria.controller.ErrorHandler;
import com.mpoo.mensajeria.controller.MensajeriaController;
import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.repository.ChatRepository;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepository;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import java.util.List;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        UsuarioRepository usuarioRepository = new UsuarioRepositoryMemoria();
        ChatRepository chatRepository = new ChatRepositoryMemoria();

        UsuarioContactoService usuarioContactoService = new UsuarioContactoService(usuarioRepository);
        ChatMensajeriaService chatMensajeriaService = new ChatMensajeriaService(chatRepository, usuarioRepository);

        ErrorHandler errorHandler = new ErrorHandler();
        MensajeriaController controller = new MensajeriaController(
                usuarioContactoService,
                chatMensajeriaService,
                errorHandler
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
            Mensaje msg1 = controller.enviarMensajeTexto(chatDirecto.getId(), dante.getId(), "Hola Alex, ¿listo para la entrega de MPOO?");
            controller.marcarMensajeComoLeido(chatDirecto.getId(), msg1.getId(), alex.getId());

            GrupoChat grupoProyecto = controller.crearGrupo(
                    "Equipo MPOO",
                    dante.getId(),
                    Set.of(alex.getId(), sofia.getId())
            );
            controller.enviarMensajeTexto(grupoProyecto.getId(), sofia.getId(), "Ya subí mi rama al repositorio.");
            controller.enviarMensajeImagen(grupoProyecto.getId(), alex.getId(), "/img/diagrama_clases.png", "PNG");

            List<Mensaje> mensajesGrupo = controller.consultarMensajesVisibles(grupoProyecto.getId(), dante.getId());
            System.out.println("Usuarios registrados: " + controller.listarUsuarios().size());
            System.out.println("Mensajes en '" + grupoProyecto.getNombreGrupo() + "': " + mensajesGrupo.size());

        } catch (MensajeriaException | IllegalArgumentException e) {
            controller.getErrorHandler().imprimirError(e);
        }
    }
}
