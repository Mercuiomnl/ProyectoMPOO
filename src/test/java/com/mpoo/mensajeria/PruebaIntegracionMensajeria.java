package com.mpoo.mensajeria;

import com.mpoo.mensajeria.controller.ErrorHandler;
import com.mpoo.mensajeria.controller.MensajeriaController;
import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import java.util.Set;

public class PruebaIntegracionMensajeria {

    public static void main(String[] args) {
        UsuarioRepositoryMemoria usuarioRepo = new UsuarioRepositoryMemoria();
        ChatRepositoryMemoria chatRepo = new ChatRepositoryMemoria();

        UsuarioContactoService usuarioService = new UsuarioContactoService(usuarioRepo);
        ChatMensajeriaService chatService = new ChatMensajeriaService(chatRepo, usuarioRepo);
        ErrorHandler errorHandler = new ErrorHandler();

        MensajeriaController controller = new MensajeriaController(usuarioService, chatService, errorHandler);

        System.out.println("=== PRUEBAS DE INTEGRACIÓN DEL SISTEMA ===");

        // 1. Registro y duplicados
        Usuario u1 = controller.registrarUsuario("Pavel", "pavel_fi", "5510000001");
        Usuario u2 = controller.registrarUsuario("Elena", "elena_fi", "5510000002");
        Usuario u3 = controller.registrarUsuario("Marco", "marco_fi", "5510000003");
        verificar(controller.listarUsuarios().size() == 3, "Registro de usuarios desde controlador");

        try {
            controller.registrarUsuario("Copia", "pavel_fi", "5599999999");
            throw new AssertionError("Debió fallar por nombre de usuario duplicado");
        } catch (IllegalArgumentException e) {
            verificar(true, "Detección de duplicados");
        }

        // 2. Contactos
        controller.agregarContacto(u1.getId(), u2.getId(), "Elena Lab");
        controller.fijarContacto(u1.getId(), u2.getId());
        controller.agregarGrupoContacto(u1.getId(), u2.getId(), "Facultad");
        verificar(controller.listarContactos(u1.getId()).size() == 1, "Gestión completa de contactos");

        try {
            controller.agregarContacto(u1.getId(), u1.getId(), "Yo");
            throw new AssertionError("Debió bloquear autocontacto");
        } catch (ContactoInvalidoException e) {
            verificar(true, "Validación de autocontacto");
        }

        // 3. Flujo entre módulos y permisos
        Chat chatIndividual = controller.iniciarChatIndividual(u1.getId(), u2.getId());
        controller.enviarMensajeTexto(chatIndividual.getId(), u1.getId(), "Hola Elena");

        try {
            controller.enviarMensajeTexto(chatIndividual.getId(), u3.getId(), "Intruso");
            throw new AssertionError("Debió bloquear envío de no participante");
        } catch (OperacionNoPermitidaException e) {
            verificar(true, "Bloqueo de usuario externo al chat");
        }

        GrupoChat grupo = controller.crearGrupo("Equipo Final", u1.getId(), Set.of(u2.getId(), u3.getId()));
        verificar(controller.listarChatsDeUsuario(u3.getId()).size() == 1, "Consulta de chats por usuario");

        // 4. Manejo centralizado de errores
        try {
            controller.buscarUsuarioPorId(9999L);
            throw new AssertionError("Debió lanzar UsuarioNoEncontradoException");
        } catch (UsuarioNoEncontradoException e) {
            String formato = errorHandler.manejarError(e);
            verificar(formato.contains("USUARIO NO ENCONTRADO"), "Formateo en ErrorHandler");
        }

        System.out.println("\n=== TODAS LAS PRUEBAS DE INTEGRACIÓN PASARON ===");
    }

    private static void verificar(boolean condicion, String nombrePrueba) {
        if (!condicion) {
            throw new AssertionError("FALLO: " + nombrePrueba);
        }
        System.out.println("CORRECTO: " + nombrePrueba);
    }
}
