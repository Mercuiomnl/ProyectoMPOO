package com.mpoo.mensajeria.controller;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.MensajeImagen;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public class MensajeriaController {

    private final UsuarioContactoService usuarioContactoService;
    private final ChatMensajeriaService chatMensajeriaService;
    private final ErrorHandler errorHandler;

    public MensajeriaController(
            UsuarioContactoService usuarioContactoService,
            ChatMensajeriaService chatMensajeriaService,
            ErrorHandler errorHandler) {
        this.usuarioContactoService = Objects.requireNonNull(usuarioContactoService, "UsuarioContactoService es obligatorio.");
        this.chatMensajeriaService = Objects.requireNonNull(chatMensajeriaService, "ChatMensajeriaService es obligatorio.");
        this.errorHandler = Objects.requireNonNull(errorHandler, "ErrorHandler es obligatorio.");
    }

    public Usuario registrarUsuario(String nombre, String nombreUsuario, String telefono) {
        return usuarioContactoService.registrarUsuario(nombre, nombreUsuario, telefono);
    }

    public Usuario buscarUsuarioPorId(long id) {
        return usuarioContactoService.buscarUsuarioPorId(id);
    }

    public Usuario buscarUsuarioPorNombreUsuario(String nombreUsuario) {
        return usuarioContactoService.buscarUsuarioPorNombreUsuario(nombreUsuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioContactoService.obtenerUsuarios();
    }

    public void agregarContacto(long idPropietario, long idContacto, String nombrePersonalizado) {
        usuarioContactoService.agregarContacto(idPropietario, idContacto, nombrePersonalizado);
    }

    public void editarContacto(long idPropietario, long idContacto, String nuevoNombre) {
        usuarioContactoService.editarContacto(idPropietario, idContacto, nuevoNombre);
    }

    public void eliminarContacto(long idPropietario, long idContacto) {
        usuarioContactoService.eliminarContacto(idPropietario, idContacto);
    }

    public void fijarContacto(long idPropietario, long idContacto) {
        usuarioContactoService.fijarContacto(idPropietario, idContacto);
    }

    public void desfijarContacto(long idPropietario, long idContacto) {
        usuarioContactoService.desfijarContacto(idPropietario, idContacto);
    }

    public void agregarGrupoContacto(long idPropietario, long idContacto, String nombreGrupo) {
        usuarioContactoService.agregarGrupoContacto(idPropietario, idContacto, nombreGrupo);
    }

    public List<Contacto> listarContactos(long idPropietario) {
        return usuarioContactoService.obtenerContactos(idPropietario);
    }

    public Chat iniciarChatIndividual(long idUsuario1, long idUsuario2) {
        return chatMensajeriaService.crearChatIndividual(idUsuario1, idUsuario2);
    }

    public GrupoChat crearGrupo(String nombreGrupo, long idCreador, Set<Long> idsParticipantes) {
        return chatMensajeriaService.crearGrupoChat(nombreGrupo, idCreador, idsParticipantes);
    }

    public void agregarParticipanteGrupo(long idChat, long idSolicitante, long idNuevoParticipante) {
        chatMensajeriaService.agregarParticipanteGrupo(idChat, idSolicitante, idNuevoParticipante);
    }

    public void eliminarParticipanteGrupo(long idChat, long idSolicitante, long idParticipanteAEliminar) {
        chatMensajeriaService.eliminarParticipanteGrupo(idChat, idSolicitante, idParticipanteAEliminar);
    }

    public MensajeTexto enviarMensajeTexto(long idChat, long idRemitente, String contenido) {
        return chatMensajeriaService.enviarMensajeTexto(idChat, idRemitente, contenido);
    }

    public MensajeImagen enviarMensajeImagen(long idChat, long idRemitente, String rutaImagen, String formato) {
        return chatMensajeriaService.enviarMensajeImagen(idChat, idRemitente, rutaImagen, formato);
    }

    public void marcarMensajeComoLeido(long idChat, long idMensaje, long idUsuario) {
        chatMensajeriaService.marcarMensajeComoLeido(idChat, idMensaje, idUsuario);
    }

    public void eliminarMensajeParaUsuario(long idChat, long idMensaje, long idUsuario) {
        chatMensajeriaService.eliminarMensajeParaUsuario(idChat, idMensaje, idUsuario);
    }

    public List<Mensaje> consultarMensajesVisibles(long idChat, long idUsuario) {
        return chatMensajeriaService.consultarMensajesVisibles(idChat, idUsuario);
    }

    public Chat consultarChat(long idChat, long idUsuario) {
        return chatMensajeriaService.consultarChat(idChat, idUsuario);
    }

    public List<Chat> listarChatsDeUsuario(long idUsuario) {
        return chatMensajeriaService.obtenerChatsDeUsuario(idUsuario);
    }

    public ErrorHandler getErrorHandler() {
        return errorHandler;
    }
}
