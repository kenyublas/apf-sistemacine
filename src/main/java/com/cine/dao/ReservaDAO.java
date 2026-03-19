package com.cine.dao;

import com.cine.model.Reserva;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {
    private ClienteDAO clienteDAO;
    private FuncionDAO funcionDAO;

    public ReservaDAO() {
        this.clienteDAO = new ClienteDAO();
        this.funcionDAO = new FuncionDAO();
    }

    public boolean insertar(Reserva reserva) {
        String sql = "INSERT INTO reservas (cliente_id, funcion_id, cantidad_entradas, total, fecha_reserva, estado, codigo_reserva) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, reserva.getCliente().getId());
            stmt.setInt(2, reserva.getFuncion().getId());
            stmt.setInt(3, reserva.getCantidadEntradas());
            stmt.setDouble(4, reserva.getTotal());
            stmt.setTimestamp(5, Timestamp.valueOf(reserva.getFechaReserva()));
            stmt.setString(6, reserva.getEstado());
            stmt.setString(7, reserva.getCodigoReserva());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        reserva.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar reserva: " + e.getMessage());
        }
        return false;
    }

    public List<Reserva> obtenerPorCliente(int clienteId) {
        List<Reserva> reservas = new ArrayList<>();
        String sql = "SELECT id, cliente_id, funcion_id, cantidad_entradas, total, fecha_reserva, estado, codigo_reserva FROM reservas WHERE cliente_id = ? ORDER BY fecha_reserva DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reserva reserva = mapResultSetToReserva(rs);
                    if (reserva != null) {
                        reservas.add(reserva);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener reservas por cliente: " + e.getMessage());
        }
        return reservas;
    }

    public Reserva obtenerPorCodigo(String codigoReserva) {
        String sql = "SELECT id, cliente_id, funcion_id, cantidad_entradas, total, fecha_reserva, estado, codigo_reserva FROM reservas WHERE codigo_reserva = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoReserva);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReserva(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener reserva por código: " + e.getMessage());
        }
        return null;
    }

    public boolean actualizar(Reserva reserva) {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reserva.getEstado());
            stmt.setInt(2, reserva.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar reserva: " + e.getMessage());
        }
        return false;
    }

    private Reserva mapResultSetToReserva(ResultSet rs) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setId(rs.getInt("id"));

        // Obtener cliente
        reserva.setCliente(clienteDAO.obtenerPorId(rs.getInt("cliente_id")));

        // Obtener función
        reserva.setFuncion(funcionDAO.obtenerPorId(rs.getInt("funcion_id")));

        reserva.setCantidadEntradas(rs.getInt("cantidad_entradas"));
        reserva.setTotal(rs.getDouble("total"));
        reserva.setFechaReserva(rs.getTimestamp("fecha_reserva").toLocalDateTime());
        reserva.setEstado(rs.getString("estado"));
        reserva.setCodigoReserva(rs.getString("codigo_reserva"));

        return reserva;
    }
}