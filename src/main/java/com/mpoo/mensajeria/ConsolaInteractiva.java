package com.mpoo.mensajeria;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.repository.ChatRepository;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepository;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class ConsolaInteractiva {

    private final UsuarioContactoService usuarioService;
    private final ChatMensajeriaService chatService;
    private final Scanner scanner;

    public ConsolaInteractiva(UsuarioContactoService usuarioService, ChatMensajeriaService chatService) {
        this.usuarioService = usuarioService;
        this.chatService = chatService;
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        UsuarioRepository usuarioRepo = new UsuarioRepositoryMemoria();
        ChatRepository chatRepo = new ChatRepositoryMemoria();
        UsuarioContactoService usuarioService = new UsuarioContactoService(usuarioRepo);
        ChatMensajeriaService chatService = new ChatMensajeriaService(chatRepo, usuarioRepo);

        new ConsolaInteractiva(usuarioService, chatService).iniciar();
    }

    public void iniciar() {
        boolean ejecutando = true;
        while (ejecutando) {
            imprimirMenu();
            String opcion = leerTexto("Selecciona una opcion: ").trim();

            try {
                switch (opcion) {
                    case "1" -> registrarUsuario();
                    case "2" -> listarUsuarios();
                    case "3" -> agregarContacto();
                    case "4" -> listarContactos();
                    case "5" -> crearChatIndividual();
                    case "6" -> crearGrupo();
                    case "7" -> listarChatsUsuario();
                    case "8" -> enviarMensaje();
                    case "9" -> listarMensajes();
                    case "0" -> {
                        ejecutando = false;
                        System.out.println("Saliendo de la consola...");
                    }
                    default -> System.out.println("Opcion no valida.");
                }
            } catch (MensajeriaException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private void imprimirMenu() {
        System.out.println("=== MPOO MENSAJERIA - CONSOLA ===");
        System.out.println("1. Registrar usuario");
        System.out.println("2. Listar usuarios");
        System.out.println("3. Agregar contacto");
        System.out.println("4. Listar contactos de un usuario");
        System.out.println("5. Crear chat individual");
        System.out.println("6. Crear grupo");
        System.out.println("7. Listar chats de un usuario");
        System.out.println("8. Enviar mensaje de texto");
        System.out.println("9. Listar mensajes de un chat");
        System.out.println("0. Salir");
    }

    private void registrarUsuario() {
        String nombre = leerTexto("Nombre completo: ");
        String nombreUsuario = leerTexto("Nombre de usuario (@): ");
        String telefono = leerTexto("Telefono: ");

        Usuario usuario = usuarioService.registrarUsuario(nombre, nombreUsuario, telefono);
        System.out.println("Usuario registrado con ID: " + usuario.getId());
    }

    private void listarUsuarios() {
        List<Usuario> usuarios = usuarioService.obtenerUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
            return;
        }
        usuarios.forEach(u -> System.out.printf(
                "ID: %d | Nombre: %s | Usuario: %s | Tel: %s%n",
                u.getId(), u.getNombre(), u.getNombreUsuario(), u.getTelefono()
        ));
    }

    private void agregarContacto() {
        long idPropietario = leerEnteroLargo("ID del usuario propietario: ");
        long idContacto = leerEnteroLargo("ID del contacto a agregar: ");
        String alias = leerTexto("Nombre personalizado: ");

        usuarioService.agregarContacto(idPropietario, idContacto, alias);
        System.out.println("Contacto agregado correctamente.");
    }

    private void listarContactos() {
        long idPropietario = leerEnteroLargo("ID del usuario: ");
        List<Contacto> contactos = usuarioService.obtenerContactos(idPropietario);
        if (contactos.isEmpty()) {
            System.out.println("Sin contactos registrados.");
            return;
        }
        contactos.forEach(c -> System.out.printf(
                "ID: %d | Alias: %s | Usuario: %s | Fijado: %s%n",
                c.getUsuario().getId(), c.getNombrePersonalizado(), c.getUsuario().getNombreUsuario(), c.isFijado()
        ));
    }

    private void crearChatIndividual() {
        long id1 = leerEnteroLargo("ID usuario 1: ");
        long id2 = leerEnteroLargo("ID usuario 2: ");

        Chat chat = chatService.crearChatIndividual(id1, id2);
        System.out.println("Chat individual creado con ID: " + chat.getId());
    }

    private void crearGrupo() {
        String nombreGrupo = leerTexto("Nombre del grupo: ");
        long idCreador = leerEnteroLargo("ID del creador: ");
        String csvIds = leerTexto("IDs de participantes separados por coma (ej. 1,2,3): ");

        Set<Long> participantes = Arrays.stream(csvIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        GrupoChat grupo = chatService.crearGrupoChat(nombreGrupo, idCreador, participantes);
        System.out.println("Grupo '" + grupo.getNombreGrupo() + "' creado con ID: " + grupo.getId());
    }

    private void listarChatsUsuario() {
        long idUsuario = leerEnteroLargo("ID del usuario: ");
        List<Chat> chats = chatService.obtenerChatsDeUsuario(idUsuario);
        if (chats.isEmpty()) {
            System.out.println("El usuario no participa en chats.");
            return;
        }
        for (Chat c : chats) {
            String etiqueta = (c instanceof GrupoChat g) ? "GRUPO (" + g.getNombreGrupo() + ")" : "INDIVIDUAL";
            System.out.printf("Chat ID: %d | Tipo: %s | Activo: %s%n", c.getId(), etiqueta, c.isActivo());
        }
    }

    private void enviarMensaje() {
        long idChat = leerEnteroLargo("ID del chat: ");
        long idRemitente = leerEnteroLargo("ID del remitente: ");
        String contenido = leerTexto("Mensaje: ");

        MensajeTexto mensaje = chatService.enviarMensajeTexto(idChat, idRemitente, contenido);
        System.out.println("Mensaje enviado con ID: " + mensaje.getId());
    }

 
private void listarMensajes() {
    long idChat = leerEnteroLargo("ID del chat: ");
    long idUsuario = leerEnteroLargo("ID del usuario que consulta: ");

    List<Mensaje> mensajes = chatService.consultarMensajesVisibles(idChat, idUsuario);

    if (mensajes.isEmpty()) {
        System.out.println("No hay mensajes visibles en este chat.");
        return;
    }

    mensajes.forEach(m -> System.out.printf(
            "[%s] %s (ID %d): %s%n",
            m.getFechaEnvio(),
            m.getRemitente().getNombreUsuario(),
            m.getId(),
            m.obtenerResumenContenido()
    ));
}


    private String leerTexto(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private long leerEnteroLargo(String prompt) {
        while (true) {
            String entrada = leerTexto(prompt).trim();
            try {
                return Long.parseLong(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un numero valido.");
            }
        }
    }
}