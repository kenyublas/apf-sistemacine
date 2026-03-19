package com.cine.dao;

import com.cine.model.Funcion;
import com.cine.model.Pelicula;
import com.cine.model.Sala;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FuncionDAO {
    private PeliculaDAO peliculaDAO;
    private SalaDAO salaDAO;

    public FuncionDAO() {
        this.peliculaDAO = new PeliculaDAO();
        this.salaDAO = new SalaDAO();
    }

    public List<Funcion> obtenerTodas() {
        List<Funcion> funciones = new ArrayList<>();
        String sql = "SELECT id, pelicula_id, sala_id, fecha_hora, precio, asientos_disponibles, activa FROM funciones WHERE activa = true ORDER BY fecha_hora";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Funcion funcion = mapResultSetToFuncion(rs);
                if (funcion != null) {
                    funciones.add(funcion);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener funciones: " + e.getMessage());
        }
        return funciones;
    }

    public Funcion obtenerPorId(int id) {
        String sql = "SELECT id, pelicula_id, sala_id, fecha_hora, precio, asientos_disponibles, activa FROM funciones WHERE id = ? AND activa = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFuncion(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener función por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(Funcion funcion) {
        String sql = "INSERT INTO funciones (pelicula_id, sala_id, fecha_hora, precio, asientos_disponibles) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, funcion.getPelicula().getId());
            stmt.setInt(2, funcion.getSala().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(funcion.getFechaHora()));
            stmt.setDouble(4, funcion.getPrecio());
            stmt.setInt(5, funcion.getAsientosDisponibles());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        funcion.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar función: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(Funcion funcion) {
        String sql = "UPDATE funciones SET pelicula_id = ?, sala_id = ?, fecha_hora = ?, precio = ?, asientos_disponibles = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, funcion.getPelicula().getId());
            stmt.setInt(2, funcion.getSala().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(funcion.getFechaHora()));
            stmt.setDouble(4, funcion.getPrecio());
            stmt.setInt(5, funcion.getAsientosDisponibles());
            stmt.setInt(6, funcion.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar función: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE funciones SET activa = false WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar función: " + e.getMessage());
        }
        return false;
    }

    /**
     * Verifica si hay conflicto de horarios en una sala
     */
    public boolean existeConflictoHorario(Sala sala, LocalDateTime fechaHora, int duracionPelicula, Integer funcionIdExcluir) {
        String sql = "SELECT COUNT(*) as count FROM funciones f " +
                "JOIN peliculas p ON f.pelicula_id = p.id " +
                "WHERE f.sala_id = ? AND f.activa = true AND f.id != ? " +
                "AND (? BETWEEN f.fecha_hora AND DATE_ADD(f.fecha_hora, INTERVAL p.duracion MINUTE) " +
                "OR DATE_ADD(?, INTERVAL ? MINUTE) BETWEEN f.fecha_hora AND DATE_ADD(f.fecha_hora, INTERVAL p.duracion MINUTE))";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sala.getId());
            stmt.setInt(2, funcionIdExcluir != null ? funcionIdExcluir : -1);
            stmt.setTimestamp(3, Timestamp.valueOf(fechaHora));
            stmt.setTimestamp(4, Timestamp.valueOf(fechaHora));
            stmt.setInt(5, duracionPelicula);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al verificar conflicto de horario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Obtiene funciones por película
     */
    public List<Funcion> obtenerPorPelicula(int peliculaId) {
        List<Funcion> funciones = new ArrayList<>();
        String sql = "SELECT id, pelicula_id, sala_id, fecha_hora, precio, asientos_disponibles, activa " +
                "FROM funciones WHERE pelicula_id = ? AND activa = true AND fecha_hora > NOW() " +
                "ORDER BY fecha_hora";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, peliculaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Funcion funcion = mapResultSetToFuncion(rs);
                    if (funcion != null) {
                        funciones.add(funcion);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener funciones por película: " + e.getMessage());
        }
        return funciones;
    }

    private Funcion mapResultSetToFuncion(ResultSet rs) throws SQLException {
        Funcion funcion = new Funcion();
        funcion.setId(rs.getInt("id"));

        // Obtener película
        Pelicula pelicula = peliculaDAO.obtenerPorId(rs.getInt("pelicula_id"));
        funcion.setPelicula(pelicula);

        // Obtener sala
        Sala sala = salaDAO.obtenerPorId(rs.getInt("sala_id"));
        funcion.setSala(sala);

        // Fecha y hora
        Timestamp timestamp = rs.getTimestamp("fecha_hora");
        funcion.setFechaHora(timestamp.toLocalDateTime());

        funcion.setPrecio(rs.getDouble("precio"));
        funcion.setAsientosDisponibles(rs.getInt("asientos_disponibles"));
        funcion.setActiva(rs.getBoolean("activa"));

        return funcion;
    }
}