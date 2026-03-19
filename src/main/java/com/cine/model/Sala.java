package com.cine.model;

/**
 * Representa una sala de cine en el sistema.
 */
public class Sala {
    private int id;
    private String nombre;
    private int capacidad;
    private String caracteristicas;
    private boolean activa;

    // Constructores
    public Sala() {}

    public Sala(String nombre, int capacidad, String caracteristicas) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.caracteristicas = caracteristicas;
        this.activa = true;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public String getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(String caracteristicas) { this.caracteristicas = caracteristicas; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    @Override
    public String toString() {
        return String.format("Sala{id=%d, nombre='%s', capacidad=%d, activa=%s}",
                id, nombre, capacidad, activa);
    }

    /**
     * Obtiene la información completa de la sala para mostrar en combos
     */
    public String getInfoCompleta() {
        return String.format("%s (%d asientos) - %s", nombre, capacidad, caracteristicas);
    }
}