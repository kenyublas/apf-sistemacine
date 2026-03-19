package com.cine.service;

import com.cine.dao.FuncionDAO;
import com.cine.model.Funcion;
import com.cine.model.Pelicula;
import com.cine.model.Sala;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para la lógica de negocio de funciones.
 * Maneja validaciones, conflictos de horarios y operaciones relacionadas con funciones.
 */
public class FuncionService {
    private FuncionDAO funcionDAO;
    private PeliculaService peliculaService;
    private SalaService salaService;

    public FuncionService() {
        this.funcionDAO = new FuncionDAO();
        this.peliculaService = new PeliculaService();
        this.salaService = new SalaService();
    }

    /**
     * Obtiene todas las funciones activas del sistema
     * @return Lista de funciones activas
     */
    public List<Funcion> obtenerTodasLasFunciones() {
        return funcionDAO.obtenerTodas();
    }

    /**
     * Obtiene una función específica por su ID
     * @param id ID de la función a buscar
     * @return Función encontrada o null si no existe
     */
    public Funcion obtenerFuncionPorId(int id) {
        return funcionDAO.obtenerPorId(id);
    }

    /**
     * Crea una nueva función en el sistema después de validar los datos
     * @param funcion Función a crear
     * @return true si se creó correctamente, false en caso contrario
     */
    public boolean crearFuncion(Funcion funcion) {
        if (validarFuncion(funcion) && !existeConflictoHorario(funcion)) {
            return funcionDAO.insertar(funcion);
        }
        return false;
    }

    /**
     * Actualiza una función existente en el sistema
     * @param funcion Función con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarFuncion(Funcion funcion) {
        if (validarFuncion(funcion) && !existeConflictoHorario(funcion)) {
            return funcionDAO.actualizar(funcion);
        }
        return false;
    }

    /**
     * Elimina una función del sistema (borrado lógico)
     * @param id ID de la función a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarFuncion(int id) {
        return funcionDAO.eliminar(id);
    }

    /**
     * Obtiene funciones por película
     * @param peliculaId ID de la película
     * @return Lista de funciones para la película especificada
     */
    public List<Funcion> obtenerFuncionesPorPelicula(int peliculaId) {
        return funcionDAO.obtenerPorPelicula(peliculaId);
    }

    /**
     * Obtiene funciones futuras (a partir de la fecha y hora actual)
     * @return Lista de funciones futuras
     */
    public List<Funcion> obtenerFuncionesFuturas() {
        List<Funcion> todasLasFunciones = obtenerTodasLasFunciones();
        LocalDateTime ahora = LocalDateTime.now();

        return todasLasFunciones.stream()
                .filter(funcion -> funcion.getFechaHora().isAfter(ahora))
                .toList();
    }

    /**
     * Obtiene funciones por fecha específica
     * @param fecha Fecha para filtrar (solo fecha, sin hora)
     * @return Lista de funciones para la fecha especificada
     */
    public List<Funcion> obtenerFuncionesPorFecha(java.time.LocalDate fecha) {
        List<Funcion> todasLasFunciones = obtenerTodasLasFunciones();

        return todasLasFunciones.stream()
                .filter(funcion -> funcion.getFechaHora().toLocalDate().equals(fecha))
                .toList();
    }

    /**
     * Valida los datos de una función antes de guardarla
     * @param funcion Función a validar
     * @return true si la función es válida, false en caso contrario
     */
    private boolean validarFuncion(Funcion funcion) {
        // Validar película
        if (funcion.getPelicula() == null || funcion.getPelicula().getId() <= 0) {
            return false;
        }

        // Validar que la película exista
        Pelicula pelicula = peliculaService.obtenerPeliculaPorId(funcion.getPelicula().getId());
        if (pelicula == null) {
            return false;
        }

        // Validar sala
        if (funcion.getSala() == null || funcion.getSala().getId() <= 0) {
            return false;
        }

        // Validar que la sala exista
        Sala sala = salaService.obtenerSalaPorId(funcion.getSala().getId());
        if (sala == null) {
            return false;
        }

        // Validar fecha y hora (debe ser en el futuro)
        if (funcion.getFechaHora() == null || funcion.getFechaHora().isBefore(LocalDateTime.now())) {
            return false;
        }

        // Validar precio (debe ser positivo)
        if (funcion.getPrecio() <= 0) {
            return false;
        }

        // Validar asientos disponibles (no puede ser negativo)
        if (funcion.getAsientosDisponibles() < 0) {
            return false;
        }

        // Validar que los asientos disponibles no excedan la capacidad de la sala
        if (funcion.getAsientosDisponibles() > sala.getCapacidad()) {
            return false;
        }

        return true;
    }

    /**
     * Verifica si existe conflicto de horarios para una función
     * @param funcion Función a verificar
     * @return true si existe conflicto, false en caso contrario
     */
    private boolean existeConflictoHorario(Funcion funcion) {
        // Obtener la duración de la película
        int duracionPelicula = funcion.getPelicula().getDuracion();

        // Si es una función nueva (id = 0), excluir = null, si es edición, excluir su propio id
        Integer funcionIdExcluir = (funcion.getId() > 0) ? funcion.getId() : null;

        return funcionDAO.existeConflictoHorario(
                funcion.getSala(),
                funcion.getFechaHora(),
                duracionPelicula,
                funcionIdExcluir
        );
    }

    /**
     * Verifica si hay asientos disponibles para una función
     * @param funcionId ID de la función
     * @param cantidad Cantidad de asientos requeridos
     * @return true si hay asientos disponibles, false en caso contrario
     */
    public boolean hayAsientosDisponibles(int funcionId, int cantidad) {
        Funcion funcion = obtenerFuncionPorId(funcionId);
        return funcion != null && funcion.getAsientosDisponibles() >= cantidad;
    }

    /**
     * Reserva asientos para una función
     * @param funcionId ID de la función
     * @param cantidad Cantidad de asientos a reservar
     * @return true si la reserva fue exitosa, false en caso contrario
     */
    public boolean reservarAsientos(int funcionId, int cantidad) {
        Funcion funcion = obtenerFuncionPorId(funcionId);
        if (funcion != null && funcion.getAsientosDisponibles() >= cantidad) {
            funcion.setAsientosDisponibles(funcion.getAsientosDisponibles() - cantidad);
            return actualizarFuncion(funcion);
        }
        return false;
    }

    /**
     * Libera asientos reservados para una función
     * @param funcionId ID de la función
     * @param cantidad Cantidad de asientos a liberar
     * @return true si la liberación fue exitosa, false en caso contrario
     */
    public boolean liberarAsientos(int funcionId, int cantidad) {
        Funcion funcion = obtenerFuncionPorId(funcionId);
        if (funcion != null) {
            Sala sala = salaService.obtenerSalaPorId(funcion.getSala().getId());
            int nuevosAsientos = funcion.getAsientosDisponibles() + cantidad;

            // Verificar que no se exceda la capacidad de la sala
            if (nuevosAsientos <= sala.getCapacidad()) {
                funcion.setAsientosDisponibles(nuevosAsientos);
                return actualizarFuncion(funcion);
            }
        }
        return false;
    }

    /**
     * Obtiene las funciones para la cartelera (futuras y con asientos disponibles)
     * @return Lista de funciones para mostrar en cartelera
     */
    public List<Funcion> obtenerCartelera() {
        List<Funcion> funcionesFuturas = obtenerFuncionesFuturas();

        return funcionesFuturas.stream()
                .filter(Funcion::hayAsientosDisponibles)
                .toList();
    }

    /**
     * Obtiene funciones por género de película
     * @param genero Género a filtrar
     * @return Lista de funciones del género especificado
     */
    public List<Funcion> obtenerFuncionesPorGenero(String genero) {
        List<Funcion> cartelera = obtenerCartelera();

        return cartelera.stream()
                .filter(funcion -> funcion.getPelicula().getGenero().equalsIgnoreCase(genero))
                .toList();
    }
}