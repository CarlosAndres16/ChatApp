package com.chatapp.ws;

import com.chatapp.model.Grupo;
import com.chatapp.model.Usuario;
import com.chatapp.repo.GrupoRepository;
import com.chatapp.repo.UsuarioRepository;
import com.chatapp.service.AuthService;
import com.chatapp.service.MessageService;
import com.chatapp.service.PresenceService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final AuthService authService;
    private final PresenceService presenceService;
    private final MessageService messageService;
    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ObjectMapper om = new ObjectMapper();

    private final Map<String, String> userBySessionId = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(AuthService authService,
                                PresenceService presenceService,
                                MessageService messageService,
                                GrupoRepository grupoRepository,
                                UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.presenceService = presenceService;
        this.messageService = messageService;
        this.grupoRepository = grupoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {}

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode n = om.readTree(message.getPayload());
        String type = n.path("type").asText();
        switch (type) {
            case "AUTH" -> doAuth(session, n);
            case "MSG_USER" -> doMsgUser(session, n);
            case "MSG_GROUP" -> doMsgGroup(session, n);
            default -> send(session, "{\"type\":\"ERR\",\"msg\":\"unknown type\"}");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String username = userBySessionId.remove(session.getId());
        if (username != null) {
            presenceService.unbind(username);
            presenceService.setEstado(username, com.chatapp.model.Estado.INACTIVO);
        }
    }

    private void doAuth(WebSocketSession session, JsonNode n) throws IOException {
        String token = n.path("token").asText();
        authService.byToken(token).ifPresentOrElse(u -> {
            userBySessionId.put(session.getId(), u.getUsername());
            presenceService.bind(u.getUsername(), session);
            presenceService.setEstado(u.getUsername(), com.chatapp.model.Estado.ACTIVO);
            send(session, "{\"type\":\"AUTH_OK\"}");
            // Entregar pendientes al conectar
            messageService.deliverPending(u);
        }, () -> send(session, "{\"type\":\"AUTH_FAIL\"}"));
    }

    private void doMsgUser(WebSocketSession session, JsonNode n) {
        String username = userBySessionId.get(session.getId());
        if (username == null) return;
        String to = n.path("to").asText();
        String text = n.path("text").asText();
        Usuario from = usuarioRepository.findByUsername(username).orElse(null);
        if (from != null) messageService.sendToUser(from, to, text);
    }

    private void doMsgGroup(WebSocketSession session, JsonNode n) {
        String username = userBySessionId.get(session.getId());
        if (username == null) return;
        long groupId = n.path("groupId").asLong();
        String text = n.path("text").asText();
        Usuario from = usuarioRepository.findByUsername(username).orElse(null);
        if (from == null) return;
        Grupo g = grupoRepository.findById(groupId).orElse(null);
        if (g != null) {
            messageService.sendToGroup(from, g, text);
        }
    }

    private void send(WebSocketSession s, String json) {
        try { s.sendMessage(new TextMessage(json)); } catch (IOException ignored) {}
    }
}

