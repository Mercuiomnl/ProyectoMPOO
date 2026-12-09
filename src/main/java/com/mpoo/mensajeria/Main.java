
package com.mpoo.mensajeria;

import com.mpoo.mensajeria.repository.ChatRepository;
import com.mpoo.mensajeria.repository.ChatRepositoryMemoria;
import com.mpoo.mensajeria.repository.UsuarioRepository;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.ChatMensajeriaService;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {

        if (args.length > 0 && "--consola".equalsIgnoreCase(args[0])) {
            ConsolaInteractiva.main(args);
            return;
        }

        SpringApplication.run(Main.class, args);
    }

    @Bean
    UsuarioRepository usuarioRepository() {
        return new UsuarioRepositoryMemoria();
    }

    @Bean
    ChatRepository chatRepository() {
        return new ChatRepositoryMemoria();
    }

    @Bean
    UsuarioContactoService usuarioContactoService(UsuarioRepository usuarioRepository) {
        return new UsuarioContactoService(usuarioRepository);
    }

    @Bean
    ChatMensajeriaService chatMensajeriaService(
            ChatRepository chatRepository,
            UsuarioRepository usuarioRepository) {
        return new ChatMensajeriaService(chatRepository, usuarioRepository);
    }
}
