package com.chatapp.service;

import com.chatapp.model.Estado;
import com.chatapp.model.Usuario;
import com.chatapp.repo.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Usuario register(String username, String rawPassword, String ipv4) {
        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("username_taken");
        }
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setIpv4(ipv4);
        u.setEstado(Estado.ACTIVO);
        return usuarioRepository.save(u);
    }

    @Transactional
    public Optional<String> login(String username, String rawPassword, String ipv4/* <-- IP detectada automáticamente */) {
        return usuarioRepository.findByUsername(username)
                .filter(u -> encoder.matches(rawPassword, u.getPassword()))
                .map(u -> {
                    u.setIpv4(ipv4);
                    u.setEstado(Estado.ACTIVO);
                    usuarioRepository.save(u);
                    String token = UUID.randomUUID().toString();
                    tokens.put(token, u.getId());
                    return token;
                });
    }

    public Optional<Usuario> byToken(String token) {
        Long id = tokens.get(token);
        if (id == null) return Optional.empty();
        return usuarioRepository.findById(id);
    }

    @Transactional
    public void logout(String token) {
        Long id = tokens.remove(token);
        if (id != null) {
            usuarioRepository.findById(id).ifPresent(u -> {
                u.setEstado(Estado.INACTIVO);
                usuarioRepository.save(u);
            });
        }
    }
}
