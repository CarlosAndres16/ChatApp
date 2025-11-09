package com.chatapp.controller;

import com.chatapp.controller.dto.GroupDtos;
import com.chatapp.model.Grupo;
import com.chatapp.model.GrupoMiembro;
import com.chatapp.model.Usuario;
import com.chatapp.repo.GrupoMiembroRepository;
import com.chatapp.repo.GrupoRepository;
import com.chatapp.repo.UsuarioRepository;
import com.chatapp.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final AuthService authService;  
    private final GrupoRepository grupoRepository;
    private final GrupoMiembroRepository grupoMiembroRepository;
    private final UsuarioRepository usuarioRepository;

    public GroupController(AuthService authService, GrupoRepository grupoRepository, GrupoMiembroRepository grupoMiembroRepository, UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.grupoRepository = grupoRepository;
        this.grupoMiembroRepository = grupoMiembroRepository;
        this.usuarioRepository = usuarioRepository;
    }

@GetMapping
public ResponseEntity<?> list(@RequestHeader("X-Auth") @NotBlank String token) {
    return authService.byToken(token).map(u -> {
        // Buscar los grupos del usuario
        List<GrupoMiembro> ms = grupoMiembroRepository.findByUsuario(u);

        // Mapear a DTO incluyendo los miembros
        List<GroupDtos.GroupRes> out = ms.stream()
            .map(m -> {
                Grupo g = m.getGrupo();
                GroupDtos.GroupRes r = new GroupDtos.GroupRes();
                r.id = g.getId();
                r.nombre = g.getNombre();

                // obtener miembros del grupo
                List<String> miembros = grupoMiembroRepository.findByGrupo(g).stream()
                        .map(gm -> gm.getUsuario().getUsername())
                        .collect(Collectors.toList());
                r.miembros = miembros;

                return r;
            }).collect(Collectors.toList());

        return ResponseEntity.ok(out);
    }).orElse(ResponseEntity.status(401).build());
}

    @PostMapping
    public ResponseEntity<?> create(@RequestHeader("X-Auth") @NotBlank String token, @RequestBody GroupDtos.CreateGroupReq req) {
        return authService.byToken(token).map(owner -> {
            if (grupoRepository.existsByNombre(req.nombre)) return ResponseEntity.badRequest().body("Nombre ya existe");
            Grupo g = new Grupo(); g.setNombre(req.nombre); g.setCreadoPor(owner); g = grupoRepository.save(g);
            final Grupo gSaved = g; // efectivo final para lambdas
            // agregar owner y miembros
            addMember(gSaved, owner);
            if (req.miembros != null) {
                for (String un : req.miembros) {
                    usuarioRepository.findByUsername(un).ifPresent(u -> addMember(gSaved, u));
                }
            }
            GroupDtos.GroupRes r = new GroupDtos.GroupRes(); r.id = gSaved.getId(); r.nombre = gSaved.getNombre();
            return ResponseEntity.ok(r);
        }).orElse(ResponseEntity.status(401).build());
    }

    private void addMember(Grupo g, Usuario u) {
        GrupoMiembro m = new GrupoMiembro(); m.setGrupo(g); m.setUsuario(u); grupoMiembroRepository.save(m);
    }
}
