package com.chatapp.repo;

import com.chatapp.model.Mensaje;
import com.chatapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    // Mensajes directos pendientes
    List<Mensaje> findTop100ByParaUsuarioAndEntregadoFalseOrderByTsCreadoAsc(Usuario usuario);
    long countByParaUsuarioAndEntregadoFalse(Usuario usuario);

    // Mensajes de grupo pendientes para un usuario específico
    @Query("""
        SELECT m FROM Mensaje m
        JOIN m.paraGrupo g
        JOIN g.miembros gm
        WHERE gm.usuario = :user AND m.entregado = false
        ORDER BY m.tsCreado ASC
    """)
    List<Mensaje> findTop100PendingGroupMessages(@Param("user") Usuario user);

    @Query("""
        SELECT COUNT(m) FROM Mensaje m
        JOIN m.paraGrupo g
        JOIN g.miembros gm
        WHERE gm.usuario = :user AND m.entregado = false
    """)
    long countPendingGroupMessages(@Param("user") Usuario user);
}
