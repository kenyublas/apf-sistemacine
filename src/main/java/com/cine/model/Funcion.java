package com.cine.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa una función (sesión) de cine.
 */
public class Funcion {
    private int id;
    private Pelicula pelicula;
    private Sala sala;
    private LocalDateTime fechaHora;
    private double precio;
    private int asientosDisponibles;
    private boolean activa;

    // Constructores
    public Funcion() {}

    public Funcion(Pelicula pelicula, Sala sala, LocalDateTime fechaHora, double precio) {
        this.pelicula = pelicula;
        this.sala = sala;
        this.fechaHora = fechaHora;
        this.precio = precio;
        this.asientosDisponibles = sala != null ? sala.getCapacidad() : 0;
        this.activa = true;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Pelicula getPelicula() { return pelicula; }
    public void setPelicula(Pelicula pelicula) { this.pelicula = pelicula; }

    public Sala getSala() { return sala; }
    public void setSala(Sala sala) { this.sala = sala; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getAsientosDisponibles() { return asientosDisponibles; }
    public void setAsientosDisponibles(int asientosDisponibles) { this.asientosDisponibles = asientosDisponibles; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    // Métodos utilitarios
    public String getFechaFormateada() {
        return fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getHoraFormateada() {
        return fechaHora.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getFechaHoraCompleta() {
        return fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getPrecioFormateado() {
        return String.format("$%.2f", precio);
    }

    /**
     * Verifica si hay asientos disponibles
     */
    public boolean hayAsientosDisponibles() {
        return asientosDisponibles > 0;
    }

    /**
     * Verifica si la función está en el futuro
     */
    public boolean esFutura() {
        return fechaHora.isAfter(LocalDateTime.now());
    }

    @Override
    public String toString() {
        return String.format("Funcion{id=%d, pelicula='%s', sala='%s', fechaHora=%s, precio=%.2f, asientosDisponibles=%d}",
                id,
                pelicula != null ? pelicula.getTitulo() : "null",
                sala != null ? sala.getNombre() : "null",
                getFechaHoraCompleta(),
                precio,
                asientosDisponibles);
    }
}