package com.chatapp.service;

import com.chatapp.model.*;
import com.chatapp.repo.GrupoMiembroRepository;
import com.chatapp.repo.MensajeRepository;
import com.chatapp.repo.UsuarioRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class MessageService {
    private final MensajeRepository mensajeRepository;
    private final GrupoMiembroRepository grupoMiembroRepository;
    private final UsuarioRepository usuarioRepository;
    private final PresenceService presenceService;
    private final ObjectMapper om = new ObjectMapper();

    public MessageService(MensajeRepository mensajeRepository,
                          GrupoMiembroRepository grupoMiembroRepository,
                          UsuarioRepository usuarioRepository,
                          PresenceService presenceService) {
        this.mensajeRepository = mensajeRepository;
        this.grupoMiembroRepository = grupoMiembroRepository;
        this.usuarioRepository = usuarioRepository;
        this.presenceService = presenceService;
    }

    @Transactional
    public void sendToUser(Usuario from, String toUsername, String text) {
        Usuario to = usuarioRepository.findByUsername(toUsername).orElse(null);
        if (to == null) return;

        if (presenceService.isActive(to.getUsername())) {
            presenceService.safeSend(to.getUsername(), json(new WsMsg("MSG", from.getUsername(), text, null)));
        } else {
            Mensaje m = new Mensaje();
            m.setDeUsuario(from);
            m.setParaUsuario(to);
            m.setTexto(text);
            m.setTsCreado(Instant.now());
            m.setEntregado(false);
            mensajeRepository.save(m);
        }
    }

    @Transactional
    public void sendToGroup(Usuario from, Grupo grupo, String text) {
        // Entrega en tiempo real a conectados, persiste uno-a-uno para desconectados
        List<GrupoMiembro> miembros = grupoMiembroRepository.findByGrupo(grupo);
        for (GrupoMiembro gm : miembros) {
            Usuario u = gm.getUsuario();
            if (u.getId().equals(from.getId())) continue;
            if (presenceService.isActive(u.getUsername())) {
                presenceService.safeSend(u.getUsername(), json(new WsMsg("MSG", from.getUsername(), text, grupo.getId())));
            } else {
                Mensaje m = new Mensaje();
                m.setDeUsuario(from);
                m.setParaUsuario(u);
                m.setTexto("[g:" + grupo.getNombre() + "] " + text);
                m.setTsCreado(Instant.now());
                m.setEntregado(false);
                mensajeRepository.save(m);
            }
        }
    }

    @Transactional
    public long deliverPending(Usuario user) {
        long delivered = 0;
        List<Mensaje> pend = mensajeRepository.findTop100ByParaUsuarioAndEntregadoFalseOrderByTsCreadoAsc(user);
        for (Mensaje m : pend) {
            presenceService.safeSend(user.getUsername(), json(new WsMsg("MSG", m.getDeUsuario().getUsername(), m.getTexto(), m.getParaGrupo() != null ? m.getParaGrupo().getId() : null)));
            m.setEntregado(true);
            mensajeRepository.save(m);
            delivered++;
        }
        return delivered;
    }

    public long pendingCount(Usuario user) {
        return mensajeRepository.countByParaUsuarioAndEntregadoFalse(user);
    }

    private String json(Object o) {
        try { return om.writeValueAsString(o); } catch (JsonProcessingException e) { return "{}"; }
    }

    public record WsMsg(String type, String from, String text, Long groupId) {}
}

