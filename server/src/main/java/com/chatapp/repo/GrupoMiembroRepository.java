package com.chatapp.repo;

import com.chatapp.model.Grupo;
import com.chatapp.model.GrupoMiembro;
import com.chatapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrupoMiembroRepository extends JpaRepository<GrupoMiembro, Long> {
    List<GrupoMiembro> findByGrupo(Grupo grupo);
    List<GrupoMiembro> findByUsuario(Usuario usuario);
}

