package com.chatapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "mensajes")
public class Mensaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "de_usuario")
    private Usuario deUsuario;

    @ManyToOne
    @JoinColumn(name = "para_usuario")
    private Usuario paraUsuario; // NULL si grupo

    @ManyToOne
    @JoinColumn(name = "para_grupo")
    private Grupo paraGrupo; // NULL si 1:1

    @Column(columnDefinition = "TEXT", nullable = false)
    private String texto;

    @Column(name = "ts_creado")
    private Instant tsCreado;

    private boolean entregado = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getDeUsuario() { return deUsuario; }
    public void setDeUsuario(Usuario deUsuario) { this.deUsuario = deUsuario; }
    public Usuario getParaUsuario() { return paraUsuario; }
    public void setParaUsuario(Usuario paraUsuario) { this.paraUsuario = paraUsuario; }
    public Grupo getParaGrupo() { return paraGrupo; }
    public void setParaGrupo(Grupo paraGrupo) { this.paraGrupo = paraGrupo; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public Instant getTsCreado() { return tsCreado; }
    public void setTsCreado(Instant tsCreado) { this.tsCreado = tsCreado; }
    public boolean isEntregado() { return entregado; }
    public void setEntregado(boolean entregado) { this.entregado = entregado; }
}
