package com.chatapp.repo;

import com.chatapp.model.Mensaje;
import com.chatapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    List<Mensaje> findTop100ByParaUsuarioAndEntregadoFalseOrderByTsCreadoAsc(Usuario usuario);
    long countByParaUsuarioAndEntregadoFalse(Usuario usuario);
}

