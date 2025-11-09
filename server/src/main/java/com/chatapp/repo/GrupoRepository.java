package com.chatapp.repo;

import com.chatapp.model.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
    boolean existsByNombre(String nombre);
}

