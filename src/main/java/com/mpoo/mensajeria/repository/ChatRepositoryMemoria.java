package com.mpoo.mensajeria.repository;

import com.mpoo.mensajeria.domain.Chat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ChatRepositoryMemoria implements ChatRepository {

    private Map<Long, Chat> chats;
    private AtomicLong siguienteId;

    public ChatRepositoryMemoria() {
        this.chats = new ConcurrentHashMap<>();
        this.siguienteId = new AtomicLong(1);
    }

    @Override
    public synchronized void guardar(Chat chat) {
        Chat entidad = Objects.requireNonNull(chat, "El chat no puede ser nulo.");
        if (entidad.getId() <= 0) {
            throw new IllegalArgumentException("El ID del chat debe ser positivo.");
        }
        if (entidad.getId() == Long.MAX_VALUE) {
            throw new IllegalArgumentException("El ID del chat excede el rango permitido.");
        }
        if (chats.putIfAbsent(entidad.getId(), entidad) != null) {
            throw new IllegalArgumentException("El ID del chat ya está registrado.");
        }
        siguienteId.updateAndGet(actual -> Math.max(actual, entidad.getId() + 1));
    }

    @Override
    public Optional<Chat> buscarPorId(long id) {
        return Optional.ofNullable(chats.get(id));
    }

    @Override
    public List<Chat> obtenerTodos() {
        return new ArrayList<>(chats.values());
    }

    @Override
    public long generarId() {
        return siguienteId.getAndIncrement();
    }
}