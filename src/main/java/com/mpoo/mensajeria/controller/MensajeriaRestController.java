package com.mpoo.mensajeria.controller;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.MensajeTexto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

import static com.mpoo.mensajeria.controller.ApiDtos.AgregarContactoRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.ChatResponse;
import static com.mpoo.mensajeria.controller.ApiDtos.ContactoResponse;
import static com.mpoo.mensajeria.controller.ApiDtos.CrearChatIndividualRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.CrearGrupoRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.EditarContactoRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.EnviarMensajeRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.GrupoContactoRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.MensajeResponse;
import static com.mpoo.mensajeria.controller.ApiDtos.OperacionGrupoRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.RegistroUsuarioRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.UsuarioOperacionRequest;
import static com.mpoo.mensajeria.controller.ApiDtos.UsuarioResponse;

@RestController
@RequestMapping("/api")
public class MensajeriaRestController {

    private final UsuarioContactoService usuarioService;
    private final ChatMensajeriaService chatService;

    public MensajeriaRestController(
            UsuarioContactoService usuarioService,
            ChatMensajeriaService chatService) {
        this.usuarioService = usuarioService;
        this.chatService = chatService;
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @Valid @RequestBody RegistroUsuarioRequest request) {
        Usuario usuario = usuarioService.registrarUsuario(
                request.nombre(),
                request.nombreUsuario(),
                request.telefono()
        );
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.getId()))
                .body(UsuarioResponse.from(usuario));
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.obtenerUsuarios().stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/usuarios/{idUsuario}")
    public UsuarioResponse buscarUsuario(@PathVariable long idUsuario) {
        return UsuarioResponse.from(usuarioService.buscarUsuarioPorId(idUsuario));
    }

    @GetMapping("/usuarios/{idPropietario}/contactos")
    public List<ContactoResponse> listarContactos(@PathVariable long idPropietario) {
        return usuarioService.obtenerContactos(idPropietario).stream()
                .map(ContactoResponse::from)
                .toList();
    }

    @GetMapping("/usuarios/{idPropietario}/contactos/{idContacto}")
    public ContactoResponse buscarContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto) {
        return ContactoResponse.from(usuarioService.buscarContacto(idPropietario, idContacto));
    }

    @PostMapping("/usuarios/{idPropietario}/contactos")
    public ResponseEntity<Void> agregarContacto(
            @PathVariable long idPropietario,
            @Valid @RequestBody AgregarContactoRequest request) {
        usuarioService.agregarContacto(
                idPropietario,
                request.idContacto(),
                request.nombrePersonalizado()
        );
        return ResponseEntity.created(
                URI.create("/api/usuarios/" + idPropietario + "/contactos/" + request.idContacto())
        ).build();
    }

    @PutMapping("/usuarios/{idPropietario}/contactos/{idContacto}")
    public ResponseEntity<Void> editarContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto,
            @Valid @RequestBody EditarContactoRequest request) {
        usuarioService.editarContacto(idPropietario, idContacto, request.nombrePersonalizado());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{idPropietario}/contactos/{idContacto}")
    public ResponseEntity<Void> eliminarContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto) {
        usuarioService.eliminarContacto(idPropietario, idContacto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/usuarios/{idPropietario}/contactos/{idContacto}/fijado")
    public ResponseEntity<Void> fijarContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto) {
        usuarioService.fijarContacto(idPropietario, idContacto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{idPropietario}/contactos/{idContacto}/fijado")
    public ResponseEntity<Void> desfijarContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto) {
        usuarioService.desfijarContacto(idPropietario, idContacto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/usuarios/{idPropietario}/contactos/{idContacto}/grupos")
    public ResponseEntity<Void> agregarGrupoContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto,
            @Valid @RequestBody GrupoContactoRequest request) {
        usuarioService.agregarGrupoContacto(
                idPropietario,
                idContacto,
                request.nombreGrupo()
        );
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/usuarios/{idPropietario}/contactos/{idContacto}/grupos")
    public ResponseEntity<Void> eliminarGrupoContacto(
            @PathVariable long idPropietario,
            @PathVariable long idContacto,
            @Valid @RequestBody GrupoContactoRequest request) {
        usuarioService.eliminarGrupoContacto(
                idPropietario,
                idContacto,
                request.nombreGrupo()
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/chats/individual")
    public ResponseEntity<ChatResponse> crearChatIndividual(
            @Valid @RequestBody CrearChatIndividualRequest request) {
        Chat chat = chatService.crearChatIndividual(request.idUsuario1(), request.idUsuario2());
        return ResponseEntity.created(
                        URI.create("/api/chats/" + chat.getId() + "?idUsuario=" + request.idUsuario1())
                )
                .body(ChatResponse.from(chat));
    }

    @PostMapping("/chats/grupos")
    public ResponseEntity<ChatResponse> crearGrupo(@Valid @RequestBody CrearGrupoRequest request) {
        GrupoChat grupo = chatService.crearGrupoChat(
                request.nombreGrupo(),
                request.idCreador(),
                request.idsParticipantes()
        );
        return ResponseEntity.created(
                        URI.create("/api/chats/" + grupo.getId() + "?idUsuario=" + request.idCreador())
                )
                .body(ChatResponse.from(grupo));
    }

    @GetMapping("/chats/{idChat}")
    public ChatResponse consultarChat(
            @PathVariable long idChat,
            @RequestParam long idUsuario) {
        return ChatResponse.from(chatService.consultarChat(idChat, idUsuario));
    }

    @GetMapping("/usuarios/{idUsuario}/chats")
    public List<ChatResponse> listarChats(@PathVariable long idUsuario) {
        return chatService.obtenerChatsDeUsuario(idUsuario).stream().map(ChatResponse::from).toList();
    }

    @PostMapping("/chats/{idChat}/mensajes")
    public ResponseEntity<MensajeResponse> enviarMensaje(
            @PathVariable long idChat,
            @Valid @RequestBody EnviarMensajeRequest request) {
        MensajeTexto mensaje = chatService.enviarMensajeTexto(
                idChat,
                request.idRemitente(),
                request.contenido()
        );
        return ResponseEntity.created(
                        URI.create("/api/chats/" + idChat + "/mensajes/" + mensaje.getId()
                                + "?idUsuario=" + request.idRemitente())
                )
                .body(MensajeResponse.from(mensaje));
    }

    @GetMapping("/chats/{idChat}/mensajes/{idMensaje}")
    public MensajeResponse consultarMensaje(
            @PathVariable long idChat,
            @PathVariable long idMensaje,
            @RequestParam long idUsuario) {
        return MensajeResponse.from(chatService.consultarMensajeVisible(idChat, idMensaje, idUsuario));
    }

    @GetMapping("/chats/{idChat}/mensajes")
    public List<MensajeResponse> listarMensajes(
            @PathVariable long idChat,
            @RequestParam long idUsuario) {
        return chatService.consultarMensajesVisibles(idChat, idUsuario).stream()
                .map(MensajeResponse::from)
                .toList();
    }

    @PatchMapping("/chats/{idChat}/mensajes/{idMensaje}/lectura")
    public ResponseEntity<Void> marcarComoLeido(
            @PathVariable long idChat,
            @PathVariable long idMensaje,
            @Valid @RequestBody UsuarioOperacionRequest request) {
        chatService.marcarMensajeComoLeido(idChat, idMensaje, request.idUsuario());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/chats/{idChat}/mensajes/{idMensaje}")
    public ResponseEntity<Void> eliminarMensaje(
            @PathVariable long idChat,
            @PathVariable long idMensaje,
            @RequestParam long idUsuario) {
        chatService.eliminarMensajeParaUsuario(idChat, idMensaje, idUsuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/chats/{idChat}/participantes")
    public ResponseEntity<Void> agregarParticipante(
            @PathVariable long idChat,
            @Valid @RequestBody OperacionGrupoRequest request) {
        chatService.agregarParticipanteGrupo(
                idChat,
                request.idSolicitante(),
                request.idParticipante()
        );
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/chats/{idChat}/participantes")
    public ResponseEntity<Void> eliminarParticipante(
            @PathVariable long idChat,
            @Valid @RequestBody OperacionGrupoRequest request) {
        chatService.eliminarParticipanteGrupo(
                idChat,
                request.idSolicitante(),
                request.idParticipante()
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/chats/{idChat}/administradores")
    public ResponseEntity<Void> promoverAdministrador(
            @PathVariable long idChat,
            @Valid @RequestBody OperacionGrupoRequest request) {
        chatService.promoverAdministradorGrupo(
                idChat,
                request.idSolicitante(),
                request.idParticipante()
        );
        return ResponseEntity.noContent().build();
    }
}
