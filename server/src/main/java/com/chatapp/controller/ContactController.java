package com.chatapp.controller;

import com.chatapp.controller.dto.ContactDtos;
import com.chatapp.model.Contacto;
import com.chatapp.model.Usuario;
import com.chatapp.repo.ContactoRepository;
import com.chatapp.repo.UsuarioRepository;
import com.chatapp.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;
    private final ContactoRepository contactoRepository;

    public ContactController(AuthService authService, UsuarioRepository usuarioRepository, ContactoRepository contactoRepository) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
        this.contactoRepository = contactoRepository;
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestHeader("X-Auth") @NotBlank String token) {
        return authService.byToken(token).map(owner -> {
            List<ContactDtos.ContactRes> out = contactoRepository.findByOwner(owner).stream().map(c -> {
                ContactDtos.ContactRes r = new ContactDtos.ContactRes();
                r.id = c.getContacto().getId();
                r.username = c.getContacto().getUsername();
                r.estado = c.getContacto().getEstado().name();
                return r;
            }).collect(Collectors.toList());
            return ResponseEntity.ok(out);
        }).orElse(ResponseEntity.status(401).build());
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestHeader("X-Auth") @NotBlank String token, @RequestBody ContactDtos.AddContactReq req) {
        return authService.byToken(token).map(owner -> {
            Usuario contacto = usuarioRepository.findByUsername(req.username).orElse(null);
            if (contacto == null || contacto.getId().equals(owner.getId())) return ResponseEntity.badRequest().body("Usuario no válido");
            if (!contactoRepository.existsByOwnerAndContacto(owner, contacto)) {
                Contacto c = new Contacto(); c.setOwner(owner); c.setContacto(contacto); contactoRepository.save(c);
            }
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.status(401).build());
    }
}

