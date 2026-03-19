package com.cine.dao;

import com.cine.model.Sala;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaDAO {

    public List<Sala> obtenerTodas() {
        List<Sala> salas = new ArrayList<>();
        String sql = "SELECT id, nombre, capacidad, caracteristicas, activa FROM salas WHERE activa = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Sala sala = mapResultSetToSala(rs);
                salas.add(sala);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener salas: " + e.getMessage());
        }
        return salas;
    }

    public Sala obtenerPorId(int id) {
        String sql = "SELECT id, nombre, capacidad, caracteristicas, activa FROM salas WHERE id = ? AND activa = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSala(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener sala por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(Sala sala) {
        String sql = "INSERT INTO salas (nombre, capacidad, caracteristicas) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, sala.getNombre());
            stmt.setInt(2, sala.getCapacidad());
            stmt.setString(3, sala.getCaracteristicas());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        sala.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar sala: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(Sala sala) {
        String sql = "UPDATE salas SET nombre = ?, capacidad = ?, caracteristicas = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sala.getNombre());
            stmt.setInt(2, sala.getCapacidad());
            stmt.setString(3, sala.getCaracteristicas());
            stmt.setInt(4, sala.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar sala: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE salas SET activa = false WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar sala: " + e.getMessage());
        }
        return false;
    }

    private Sala mapResultSetToSala(ResultSet rs) throws SQLException {
        Sala sala = new Sala();
        sala.setId(rs.getInt("id"));
        sala.setNombre(rs.getString("nombre"));
        sala.setCapacidad(rs.getInt("capacidad"));
        sala.setCaracteristicas(rs.getString("caracteristicas"));
        sala.setActiva(rs.getBoolean("activa"));
        return sala;
    }
}