package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Chat;
import java.util.List;
import java.util.Optional;

public interface ChatRepository {
    void guardar(Chat chat);
    Optional<Chat> buscarPorId(long id);
    List<Chat> obtenerTodos();
    long generarId();
}