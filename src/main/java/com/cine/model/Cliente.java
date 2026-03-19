package com.cine.model;

import java.time.LocalDate;

/**
 * Representa un cliente en el sistema de cine.
 * Extiende la información del usuario para clientes.
 */
public class Cliente {
    private int id;
    private Usuario usuario;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private LocalDate fechaRegistro;

    // Constructores
    public Cliente() {}

    public Cliente(Usuario usuario, String nombreCompleto, String email, String telefono) {
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.telefono = telefono;
        this.fechaRegistro = LocalDate.now();
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    @Override
    public String toString() {
        return String.format("Cliente{id=%d, nombre='%s', email='%s', usuarioId=%d}",
                id, nombreCompleto, email, usuario != null ? usuario.getId() : null);
    }
}