package com.chatapp.repo;

import com.chatapp.model.Contacto;
import com.chatapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
    List<Contacto> findByOwner(Usuario owner);
    boolean existsByOwnerAndContacto(Usuario owner, Usuario contacto);
}

