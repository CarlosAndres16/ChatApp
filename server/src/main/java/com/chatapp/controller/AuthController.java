package com.chatapp.controller;

import com.chatapp.controller.dto.AuthDtos;
import com.chatapp.model.Usuario;
import com.chatapp.service.AuthService;
import com.chatapp.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final MessageService messageService;

    public AuthController(AuthService authService, MessageService messageService) {
        this.authService = authService;
        this.messageService = messageService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthDtos.RegisterReq req, HttpServletRequest request) {
        if (req.username == null || req.password == null) return ResponseEntity.badRequest().body("faltan datos");
        
        // String ip = (req.ipv4 != null && !req.ipv4.isBlank()) ? req.ipv4.trim() : null;
        // if (ip == null) return ResponseEntity.badRequest().body("ipv4 requerida");
        //if (!ip.matches("^((25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.|$)){4}$")) return ResponseEntity.badRequest().body("ipv4 invalida");
        String ip = request.getRemoteAddr();
        try {
            Usuario u = authService.register(req.username.trim(), req.password, ip);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException iae) {
            if ("username_taken".equals(iae.getMessage())) return ResponseEntity.status(409).body("username ya existe");
            return ResponseEntity.badRequest().body("datos invalidos");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("error");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDtos.LoginReq req, HttpServletRequest request) {
        String ip = request.getRemoteAddr(); // IP automática por defecto
        /**if (req.ipv4 != null && !req.ipv4.isBlank()) {
            String candidate = req.ipv4.trim();
            if (!candidate.matches("^((25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.|$)){4}$")) {
                return ResponseEntity.badRequest().body("ipv4 invalida");
            }
            ip = candidate;
        }
        **/
        
        var tokenOpt = authService.login(req.username, req.password, ip);
        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Credenciales inválidas");
        }

        var userOpt = authService.byToken(tokenOpt.get());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(500).body("Usuario no encontrado");
        }

        var u = userOpt.get();
        long pend = messageService.pendingCount(u);
        AuthDtos.LoginRes res = new AuthDtos.LoginRes();
        res.token = tokenOpt.get();
        res.userId = u.getId();
        res.username = u.getUsername();
        res.pending = pend;
        return ResponseEntity.ok(res);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("X-Auth") @NotBlank String token) {
        authService.logout(token);
        return ResponseEntity.ok().build();
    }
}
