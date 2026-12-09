package com.mpoo.mensajeria.service;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.MensajeImagen;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.MensajeriaException;
import com.mpoo.mensajeria.exception.OperacionNoPermitidaException;
import com.mpoo.mensajeria.exception.UsuarioNoEncontradoException;
import com.mpoo.mensajeria.repository.ChatRepository;
import com.mpoo.mensajeria.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

public class ChatMensajeriaService {

    private final ChatRepository chatRepository;
    private final UsuarioRepository usuarioRepository;
    private final AtomicLong generadorIdChat;
    private final AtomicLong generadorIdMensaje;

    public ChatMensajeriaService(ChatRepository chatRepository, UsuarioRepository usuarioRepository) {
        this.chatRepository = Objects.requireNonNull(chatRepository, "El repositorio de chats no puede ser nulo.");
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository, "El repositorio de usuarios no puede ser nulo.");
        this.generadorIdChat = new AtomicLong(1);
        this.generadorIdMensaje = new AtomicLong(1);
    }

    public Chat crearChatIndividual(long idUsuario1, long idUsuario2) {
        if (idUsuario1 == idUsuario2) {
            throw new OperacionNoPermitidaException("No se puede crear un chat individual con el mismo usuario.");
        }
        Usuario usuario1 = obtenerUsuarioValidado(idUsuario1);
        Usuario usuario2 = obtenerUsuarioValidado(idUsuario2);

        Set<Usuario> participantes = new HashSet<>();
        participantes.add(usuario1);
        participantes.add(usuario2);

        long idChat = generadorIdChat.getAndIncrement();
        Chat chat = new Chat(idChat, participantes, LocalDateTime.now());
        chatRepository.guardar(chat);
        return chat;
    }

    public GrupoChat crearGrupoChat(String nombreGrupo, long idCreador, Set<Long> idsParticipantes) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            throw new MensajeriaException("El nombre del grupo es obligatorio.");
        }
        Usuario creador = obtenerUsuarioValidado(idCreador);
        Set<Usuario> participantes = new HashSet<>();
        participantes.add(creador);

        if (idsParticipantes != null) {
            for (Long idParticipante : idsParticipantes) {
                participantes.add(obtenerUsuarioValidado(idParticipante));
            }
        }

        long idGrupo = generadorIdChat.getAndIncrement();
        GrupoChat grupo = new GrupoChat(idGrupo, nombreGrupo.trim(), creador, participantes, LocalDateTime.now());
        chatRepository.guardar(grupo);
        return grupo;
    }

    public void agregarParticipanteGrupo(long idChat, long idSolicitante, long idNuevoParticipante) {
        GrupoChat grupo = obtenerGrupoValidado(idChat);
        Usuario solicitante = obtenerUsuarioValidado(idSolicitante);
        Usuario nuevoParticipante = obtenerUsuarioValidado(idNuevoParticipante);

        validarPermisoAdministrador(grupo, solicitante);
        grupo.agregarParticipante(nuevoParticipante);
    }

    public void eliminarParticipanteGrupo(long idChat, long idSolicitante, long idParticipanteAEliminar) {
        GrupoChat grupo = obtenerGrupoValidado(idChat);
        Usuario solicitante = obtenerUsuarioValidado(idSolicitante);
        Usuario objetivo = obtenerUsuarioValidado(idParticipanteAEliminar);

        validarPermisoAdministrador(grupo, solicitante);
        grupo.eliminarParticipante(objetivo);
    }

    public MensajeTexto enviarMensajeTexto(long idChat, long idRemitente, String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new MensajeriaException("El contenido del mensaje no puede estar vacío.");
        }
        Chat chat = obtenerChatValidado(idChat);
        Usuario remitente = obtenerUsuarioValidado(idRemitente);
        validarEsParticipante(chat, remitente);

        long idMensaje = generadorIdMensaje.getAndIncrement();
        MensajeTexto mensaje = new MensajeTexto(idMensaje, remitente, LocalDateTime.now(), contenido.trim());
        chat.agregarMensaje(mensaje);
        return mensaje;
    }

    public MensajeImagen enviarMensajeImagen(long idChat, long idRemitente, String rutaImagen, String formato) {
        if (rutaImagen == null || rutaImagen.isBlank()) {
            throw new MensajeriaException("La ruta de la imagen es obligatoria.");
        }
        if (formato == null || formato.isBlank()) {
            throw new MensajeriaException("El formato de la imagen es obligatorio.");
        }
        Chat chat = obtenerChatValidado(idChat);
        Usuario remitente = obtenerUsuarioValidado(idRemitente);
        validarEsParticipante(chat, remitente);

        long idMensaje = generadorIdMensaje.getAndIncrement();
        MensajeImagen mensaje = new MensajeImagen(idMensaje, remitente, LocalDateTime.now(), rutaImagen.trim(), formato.trim());
        chat.agregarMensaje(mensaje);
        return mensaje;
    }

    public void marcarMensajeComoLeido(long idChat, long idMensaje, long idUsuario) {
        Chat chat = obtenerChatValidado(idChat);
        Usuario usuario = obtenerUsuarioValidado(idUsuario);
        validarEsParticipante(chat, usuario);

        Mensaje mensaje = buscarMensajeEnChat(chat, idMensaje);
        if (mensaje.getRemitente().getId() == idUsuario) {
            throw new OperacionNoPermitidaException("El remitente no puede marcar su propio mensaje como leído.");
        }
        mensaje.marcarComoLeido(idUsuario);
    }

    public void eliminarMensajeParaUsuario(long idChat, long idMensaje, long idUsuario) {
        Chat chat = obtenerChatValidado(idChat);
        Usuario usuario = obtenerUsuarioValidado(idUsuario);
        validarEsParticipante(chat, usuario);

        Mensaje mensaje = buscarMensajeEnChat(chat, idMensaje);
        mensaje.eliminarParaUsuario(idUsuario);
    }

    public List<Mensaje> consultarMensajesVisibles(long idChat, long idUsuario) {
        Chat chat = obtenerChatValidado(idChat);
        Usuario usuario = obtenerUsuarioValidado(idUsuario);
        validarEsParticipante(chat, usuario);

        List<Mensaje> visibles = new ArrayList<>();
        for (Mensaje mensaje : chat.getMensajes()) {
            if (!mensaje.estaEliminadoPara(idUsuario)) {
                visibles.add(mensaje);
            }
        }
        return visibles;
    }

    public Chat consultarChat(long idChat, long idUsuario) {
        Chat chat = obtenerChatValidado(idChat);
        Usuario usuario = obtenerUsuarioValidado(idUsuario);
        validarEsParticipante(chat, usuario);
        return chat;
    }

    public List<Chat> obtenerChatsDeUsuario(long idUsuario) {
        Usuario usuario = obtenerUsuarioValidado(idUsuario);
        List<Chat> resultado = new ArrayList<>();
        for (Chat chat : chatRepository.obtenerTodos()) {
            if (chat.getParticipantes().contains(usuario)) {
                resultado.add(chat);
            }
        }
        return resultado;
    }

    private Usuario obtenerUsuarioValidado(long idUsuario) {
        return usuarioRepository.buscarPorId(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException("No existe un usuario con ID: " + idUsuario));
    }

    private Chat obtenerChatValidado(long idChat) {
        return chatRepository.buscarPorId(idChat)
                .orElseThrow(() -> new MensajeriaException("No existe un chat con ID: " + idChat));
    }

    private GrupoChat obtenerGrupoValidado(long idChat) {
        Chat chat = obtenerChatValidado(idChat);
        if (!(chat instanceof GrupoChat grupo)) {
            throw new OperacionNoPermitidaException("La conversación con ID " + idChat + " no es un grupo.");
        }
        return grupo;
    }

    private void validarEsParticipante(Chat chat, Usuario usuario) {
        if (!chat.getParticipantes().contains(usuario)) {
            throw new OperacionNoPermitidaException(
                    "El usuario '" + usuario.getNombreUsuario() + "' no pertenece al chat " + chat.getId()
            );
        }
    }

    private void validarPermisoAdministrador(GrupoChat grupo, Usuario solicitante) {
        validarEsParticipante(grupo, solicitante);
        if (!grupo.getAdministradores().contains(solicitante)) {
            throw new OperacionNoPermitidaException(
                    "El usuario '" + solicitante.getNombreUsuario() + "' no tiene permisos de administrador en el grupo."
            );
        }
    }

    private Mensaje buscarMensajeEnChat(Chat chat, long idMensaje) {
        for (Mensaje mensaje : chat.getMensajes()) {
            if (mensaje.getId() == idMensaje) {
                return mensaje;
            }
        }
        throw new MensajeriaException("No existe el mensaje con ID " + idMensaje + " en el chat " + chat.getId());
    }
}
