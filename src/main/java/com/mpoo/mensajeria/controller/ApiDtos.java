package com.mpoo.mensajeria.controller;

import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.GrupoChat;
import com.mpoo.mensajeria.domain.Mensaje;
import com.mpoo.mensajeria.domain.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ApiDtos {

    private ApiDtos() {
    }

    public record RegistroUsuarioRequest(
            @NotBlank(message = "El nombre es obligatorio.") String nombre,
            @NotBlank(message = "El nombre de usuario es obligatorio.") String nombreUsuario,
            @NotBlank(message = "El teléfono es obligatorio.") String telefono) {
    }

    public record AgregarContactoRequest(
            @Positive long idContacto,
            @NotBlank(message = "El nombre personalizado es obligatorio.") String nombrePersonalizado) {
    }

    public record EditarContactoRequest(
            @NotBlank(message = "El nombre personalizado es obligatorio.") String nombrePersonalizado) {
    }

    public record GrupoContactoRequest(
            @NotBlank(message = "El nombre del grupo es obligatorio.") String nombreGrupo) {
    }

    public record CrearChatIndividualRequest(
            @Positive long idUsuario1,
            @Positive long idUsuario2) {
    }

    public record CrearGrupoRequest(
            @NotBlank(message = "El nombre del grupo es obligatorio.") String nombreGrupo,
            @Positive long idCreador,
            @NotNull(message = "La lista de participantes es obligatoria.")
            Set<@Positive(message = "Los IDs de participantes deben ser positivos.") Long> idsParticipantes) {
    }

    public record EnviarMensajeRequest(
            @Positive long idRemitente,
            @NotBlank(message = "El contenido del mensaje es obligatorio.") String contenido) {
    }

    public record OperacionGrupoRequest(
            @Positive long idSolicitante,
            @Positive long idParticipante) {
    }

    public record UsuarioOperacionRequest(@Positive long idUsuario) {
    }

    public record UsuarioResponse(
            long id,
            String nombre,
            String nombreUsuario,
            String telefono) {

        static UsuarioResponse from(Usuario usuario) {
            return new UsuarioResponse(
                    usuario.getId(),
                    usuario.getNombre(),
                    usuario.getNombreUsuario(),
                    usuario.getTelefono()
            );
        }
    }

    public record ContactoResponse(
            long idUsuario,
            String nombreUsuario,
            String nombrePersonalizado,
            boolean fijado,
            Set<String> grupos) {

        static ContactoResponse from(Contacto contacto) {
            return new ContactoResponse(
                    contacto.getUsuario().getId(),
                    contacto.getUsuario().getNombreUsuario(),
                    contacto.getNombrePersonalizado(),
                    contacto.isFijado(),
                    contacto.getGrupos()
            );
        }
    }

    public record ChatResponse(
            long id,
            String tipo,
            String nombre,
            List<Long> participantes,
            List<Long> administradores,
            LocalDateTime fechaCreacion,
            boolean activo) {

        static ChatResponse from(Chat chat) {
            boolean grupo = chat instanceof GrupoChat;
            String nombre = grupo ? ((GrupoChat) chat).getNombreGrupo() : null;
            List<Long> administradores = grupo
                    ? ((GrupoChat) chat).getAdministradores().stream().map(Usuario::getId).toList()
                    : List.of();
            return new ChatResponse(
                    chat.getId(),
                    grupo ? "GRUPO" : "INDIVIDUAL",
                    nombre,
                    chat.getParticipantes().stream().map(Usuario::getId).toList(),
                    administradores,
                    chat.getFechaCreacion(),
                    chat.isActivo()
            );
        }
    }

    public record MensajeResponse(
            long id,
            long idRemitente,
            String nombreUsuarioRemitente,
            LocalDateTime fechaEnvio,
            String contenido,
            Map<Long, String> estadosLectura,
            Set<Long> usuariosQueEliminaron) {

        static MensajeResponse from(Mensaje mensaje) {
            Map<Long, String> estados = mensaje.getEstadosLectura().entrySet().stream()
                    .collect(java.util.stream.Collectors.toUnmodifiableMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().name()
                    ));
            return new MensajeResponse(
                    mensaje.getId(),
                    mensaje.getRemitente().getId(),
                    mensaje.getRemitente().getNombreUsuario(),
                    mensaje.getFechaEnvio(),
                    mensaje.obtenerResumenContenido(),
                    estados,
                    mensaje.getUsuariosQueEliminaron()
            );
        }
    }

    public record ErrorResponse(String codigo, String mensaje) {
    }
}
