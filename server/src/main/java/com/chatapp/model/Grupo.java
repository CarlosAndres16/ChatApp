package com.chatapp.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "grupos")
public class Grupo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "creado_por")
    private Usuario creadoPor;

    // Relación con miembros del grupo
    @OneToMany(mappedBy = "grupo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrupoMiembro> miembros;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Usuario getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Usuario creadoPor) { this.creadoPor = creadoPor; }

    public List<GrupoMiembro> getMiembros() { return miembros; }
    public void setMiembros(List<GrupoMiembro> miembros) { this.miembros = miembros; }
}

