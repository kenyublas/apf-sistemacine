package com.cine.service;

import com.cine.dao.PeliculaDAO;
import com.cine.model.Pelicula;

import java.util.List;

/**
 * Servicio para la lógica de negocio de películas.
 * Actúa como intermediario entre los controladores y el DAO.
 */
public class PeliculaService {
    private PeliculaDAO peliculaDAO;

    /**
     * Constructor que inicializa el DAO
     */
    public PeliculaService() {
        this.peliculaDAO = new PeliculaDAO();
    }

    /**
     * Obtiene todas las películas activas del sistema
     * @return Lista de películas activas
     */
    public List<Pelicula> obtenerTodasLasPeliculas() {
        return peliculaDAO.obtenerTodas();
    }

    /**
     * Obtiene una película específica por su ID
     * @param id ID de la película a buscar
     * @return Película encontrada o null si no existe
     */
    public Pelicula obtenerPeliculaPorId(int id) {
        return peliculaDAO.obtenerPorId(id);
    }

    /**
     * Crea una nueva película en el sistema después de validar los datos
     * @param pelicula Película a crear
     * @return true si se creó correctamente, false en caso contrario
     */
    public boolean crearPelicula(Pelicula pelicula) {
        if (validarPelicula(pelicula)) {
            return peliculaDAO.insertar(pelicula);
        }
        return false;
    }

    /**
     * Actualiza una película existente en el sistema
     * @param pelicula Película con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarPelicula(Pelicula pelicula) {
        if (validarPelicula(pelicula)) {
            return peliculaDAO.actualizar(pelicula);
        }
        return false;
    }

    /**
     * Elimina una película del sistema (borrado lógico)
     * @param id ID de la película a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarPelicula(int id) {
        return peliculaDAO.eliminar(id);
    }

    /**
     * Valida los datos de una película antes de guardarla
     * @param pelicula Película a validar
     * @return true si la película es válida, false en caso contrario
     */
    private boolean validarPelicula(Pelicula pelicula) {
        // Validar título
        if (pelicula.getTitulo() == null || pelicula.getTitulo().trim().isEmpty()) {
            return false;
        }

        // Validar duración (debe ser positiva)
        if (pelicula.getDuracion() <= 0) {
            return false;
        }

        // Validar clasificación
        if (pelicula.getClasificacion() == null || pelicula.getClasificacion().trim().isEmpty()) {
            return false;
        }

        return true;
    }

    /**
     * Busca películas por género
     * @param genero Género a buscar
     * @return Lista de películas del género especificado
     */
    public List<Pelicula> buscarPorGenero(String genero) {
        List<Pelicula> todas = obtenerTodasLasPeliculas();
        return todas.stream()
                .filter(p -> p.getGenero() != null && p.getGenero().equalsIgnoreCase(genero))
                .toList();
    }
}