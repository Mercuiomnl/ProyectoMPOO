package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Chat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementación en memoria de {@link ChatRepository} basada en un mapa indexado por ID
 * y un generador atómico de identificadores.
 */
public class ChatRepositoryMemoria implements ChatRepository {

    private Map<Long, Chat> chats;
    private AtomicLong siguienteId;

    /**
     * Inicializa el almacenamiento en memoria para conversaciones.
     */
    public ChatRepositoryMemoria() {
        this.chats = new LinkedHashMap<>();
        this.siguienteId = new AtomicLong(1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void guardar(Chat chat) {
        Chat entidad = Objects.requireNonNull(chat, "El chat no puede ser nulo.");
        chats.put(entidad.getId(), entidad);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Chat> buscarPorId(long id) {
        return Optional.ofNullable(chats.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Chat> obtenerTodos() {
        return new ArrayList<>(chats.values());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long generarId() {
        return siguienteId.getAndIncrement();
    }
}