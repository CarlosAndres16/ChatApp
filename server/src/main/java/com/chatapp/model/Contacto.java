package com.chatapp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "contactos", uniqueConstraints = @UniqueConstraint(name = "uq_owner_contacto", columnNames = {"owner_id", "contacto_id"}))
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private Usuario owner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "contacto_id")
    private Usuario contacto;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getOwner() { return owner; }
    public void setOwner(Usuario owner) { this.owner = owner; }
    public Usuario getContacto() { return contacto; }
    public void setContacto(Usuario contacto) { this.contacto = contacto; }
}

