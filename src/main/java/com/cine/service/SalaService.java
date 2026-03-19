package com.cine.service;

import com.cine.dao.SalaDAO;
import com.cine.model.Sala;

import java.util.List;

/**
 * Servicio para la lógica de negocio de salas.
 * Maneja validaciones y operaciones relacionadas con salas.
 */
public class SalaService {
    private SalaDAO salaDAO;

    public SalaService() {
        this.salaDAO = new SalaDAO();
    }

    /**
     * Obtiene todas las salas activas del sistema
     * @return Lista de salas activas
     */
    public List<Sala> obtenerTodasLasSalas() {
        return salaDAO.obtenerTodas();
    }

    /**
     * Obtiene una sala específica por su ID
     * @param id ID de la sala a buscar
     * @return Sala encontrada o null si no existe
     */
    public Sala obtenerSalaPorId(int id) {
        return salaDAO.obtenerPorId(id);
    }

    /**
     * Crea una nueva sala en el sistema después de validar los datos
     * @param sala Sala a crear
     * @return true si se creó correctamente, false en caso contrario
     */
    public boolean crearSala(Sala sala) {
        if (validarSala(sala)) {
            return salaDAO.insertar(sala);
        }
        return false;
    }

    /**
     * Actualiza una sala existente en el sistema
     * @param sala Sala con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarSala(Sala sala) {
        if (validarSala(sala)) {
            return salaDAO.actualizar(sala);
        }
        return false;
    }

    /**
     * Elimina una sala del sistema (borrado lógico)
     * @param id ID de la sala a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarSala(int id) {
        return salaDAO.eliminar(id);
    }

    /**
     * Valida los datos de una sala antes de guardarla
     * @param sala Sala a validar
     * @return true si la sala es válida, false en caso contrario
     */
    private boolean validarSala(Sala sala) {
        // Validar nombre
        if (sala.getNombre() == null || sala.getNombre().trim().isEmpty()) {
            return false;
        }

        // Validar capacidad (debe ser positiva)
        if (sala.getCapacidad() <= 0) {
            return false;
        }

        // Validar que el nombre no sea demasiado largo
        if (sala.getNombre().length() > 50) {
            return false;
        }

        return true;
    }

    /**
     * Obtiene salas con capacidad suficiente para una cantidad de personas
     * @param cantidadPersonas Cantidad mínima de asientos requeridos
     * @return Lista de salas con capacidad suficiente
     */
    public List<Sala> obtenerSalasConCapacidadSuficiente(int cantidadPersonas) {
        List<Sala> todasLasSalas = obtenerTodasLasSalas();
        return todasLasSalas.stream()
                .filter(sala -> sala.getCapacidad() >= cantidadPersonas)
                .toList();
    }

    /**
     * Verifica si una sala está disponible para una función específica
     * @param salaId ID de la sala
     * @param fechaHora Fecha y hora de la función
     * @param duracionMinutos Duración en minutos de la función
     * @return true si la sala está disponible, false en caso contrario
     */
    public boolean verificarDisponibilidadSala(int salaId, java.time.LocalDateTime fechaHora, int duracionMinutos) {
        // Esta validación se hará en conjunto con el FuncionService
        // Por ahora retornamos true, la validación real se hará en FuncionService
        return true;
    }
}
