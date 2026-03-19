package com.cine.model;

public class Pelicula {
    private int id;
    private String titulo;
    private String genero;
    private int duracion;
    private String clasificacion;
    private String sinopsis;
    private boolean activa;
    private String imagenPath; // Nuevo campo para la ruta de la imagen

    // Constructores
    public Pelicula() {}

    public Pelicula(String titulo, String genero, int duracion, String clasificacion, String sinopsis) {
        this.titulo = titulo;
        this.genero = genero;
        this.duracion = duracion;
        this.clasificacion = clasificacion;
        this.sinopsis = sinopsis;
        this.activa = true;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public int getDuracion() { return duracion; }
    public void setDuracion(int duracion) { this.duracion = duracion; }

    public String getClasificacion() { return clasificacion; }
    public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }

    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public String getImagenPath() { return imagenPath; }
    public void setImagenPath(String imagenPath) { this.imagenPath = imagenPath; }

    @Override
    public String toString() {
        return String.format("Pelicula{id=%d, titulo='%s', genero='%s', duracion=%d, clasificacion='%s', activa=%s, imagenPath='%s'}",
                id, titulo, genero, duracion, clasificacion, activa, imagenPath);
    }

    public String getDuracionFormateada() {
        int horas = duracion / 60;
        int minutos = duracion % 60;
        return String.format("%dh %02dm", horas, minutos);
    }
}
