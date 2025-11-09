package com.chatapp.service;

import com.chatapp.model.Estado;
import com.chatapp.model.Usuario;
import com.chatapp.repo.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PresenceService {
    private final UsuarioRepository usuarioRepository;
    private final Map<String, WebSocketSession> sessionsByUsername = new ConcurrentHashMap<>();

    public PresenceService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public void bind(String username, WebSocketSession session) {
        sessionsByUsername.put(username, session);
    }

    public void unbind(String username) {
        sessionsByUsername.remove(username);
    }

    public boolean isActive(String username) {
        return sessionsByUsername.containsKey(username) && sessionsByUsername.get(username).isOpen();
    }

    public WebSocketSession sessionOf(String username) {
        return sessionsByUsername.get(username);
    }

    @Transactional
    public void setEstado(String username, Estado estado) {
        usuarioRepository.findByUsername(username).ifPresent(u -> {
            u.setEstado(estado);
            usuarioRepository.save(u);
        });
    }

    public void safeSend(String username, String payload) {
        WebSocketSession s = sessionsByUsername.get(username);
        if (s != null && s.isOpen()) {
            try { s.sendMessage(new TextMessage(payload)); } catch (IOException ignored) {}
        }
    }
}

