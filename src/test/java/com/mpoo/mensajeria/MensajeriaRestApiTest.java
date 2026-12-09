package com.mpoo.mensajeria;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpoo.mensajeria.controller.ApiDtos.AgregarContactoRequest;
import com.mpoo.mensajeria.controller.ApiDtos.CrearGrupoRequest;
import com.mpoo.mensajeria.controller.ApiDtos.EnviarMensajeRequest;
import com.mpoo.mensajeria.controller.ApiDtos.OperacionGrupoRequest;
import com.mpoo.mensajeria.controller.ApiDtos.RegistroUsuarioRequest;
import com.mpoo.mensajeria.domain.Chat;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MensajeriaRestApiTest {

    private static final AtomicLong SECUENCIA = new AtomicLong(1_000_000_000L);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioContactoService usuarioService;

    @Autowired
    private ChatMensajeriaService chatService;

    @Test
    void registraUsuarioYValidaCamposObligatorios() throws Exception {
        RegistroUsuarioRequest usuario = new RegistroUsuarioRequest(
                "Ana",
                "ana" + SECUENCIA.incrementAndGet(),
                Long.toString(SECUENCIA.incrementAndGet())
        );
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":" ","nombreUsuario":"valido","telefono":"5512345678"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void rechazaMensajesDeUsuariosExternosYMensajesVacios() throws Exception {
        Usuario emisor = crearUsuario();
        Usuario receptor = crearUsuario();
        Usuario externo = crearUsuario();
        Chat chat = chatService.crearChatIndividual(emisor.getId(), receptor.getId());

        mockMvc.perform(post("/api/chats/{idChat}/mensajes", chat.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EnviarMensajeRequest(externo.getId(), "No pertenezco")
                        )))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("OPERACION_NO_PERMITIDA"));

        mockMvc.perform(post("/api/chats/{idChat}/mensajes", chat.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EnviarMensajeRequest(emisor.getId(), "  ")
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void enviaMensajeDeTextoYDevuelveElRecursoCreado() throws Exception {
        Usuario emisor = crearUsuario();
        Usuario receptor = crearUsuario();
        Chat chat = chatService.crearChatIndividual(emisor.getId(), receptor.getId());

        mockMvc.perform(post("/api/chats/{idChat}/mensajes", chat.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EnviarMensajeRequest(emisor.getId(), "Mensaje de API")
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contenido").value("Mensaje de API"))
                .andExpect(jsonPath("$.idRemitente").value(emisor.getId()));
    }

    @Test
    void gestionaContactosYRechazaDuplicados() throws Exception {
        Usuario propietario = crearUsuario();
        Usuario contacto = crearUsuario();
        String ruta = "/api/usuarios/" + propietario.getId() + "/contactos";
        AgregarContactoRequest request = new AgregarContactoRequest(contacto.getId(), "Amiga");

        mockMvc.perform(post(ruta)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(ruta)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CONTACTO_INVALIDO"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(ruta))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombrePersonalizado").value("Amiga"));
    }

    @Test
    void bloqueaPromocionDeAdministradorPorUnNoAdministrador() throws Exception {
        Usuario creador = crearUsuario();
        Usuario participante = crearUsuario();
        Usuario nuevo = crearUsuario();
        var grupo = chatService.crearGrupoChat(
                "Equipo " + SECUENCIA.incrementAndGet(),
                creador.getId(),
                Set.of(participante.getId())
        );

        mockMvc.perform(post("/api/chats/{idChat}/administradores", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new OperacionGrupoRequest(participante.getId(), nuevo.getId())
                        )))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("OPERACION_NO_PERMITIDA"));

        mockMvc.perform(post("/api/chats/{idChat}/administradores", grupo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new OperacionGrupoRequest(creador.getId(), nuevo.getId())
                        )))
                .andExpect(status().isForbidden());
    }

    private Usuario crearUsuario() {
        long id = SECUENCIA.incrementAndGet();
        return usuarioService.registrarUsuario("Usuario " + id, "usuario" + id, Long.toString(id));
    }
}
