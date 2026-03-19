package com.cine.dao;

import com.cine.model.Pelicula;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAO {

    public List<Pelicula> obtenerTodas() {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = "SELECT id, titulo, genero, duracion, clasificacion, sinopsis, activa, imagen_path FROM peliculas WHERE activa = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pelicula pelicula = mapResultSetToPelicula(rs);
                peliculas.add(pelicula);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener películas: " + e.getMessage());
        }
        return peliculas;
    }

    public Pelicula obtenerPorId(int id) {
        String sql = "SELECT id, titulo, genero, duracion, clasificacion, sinopsis, activa, imagen_path FROM peliculas WHERE id = ? AND activa = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPelicula(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener película por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(Pelicula pelicula) {
        String sql = "INSERT INTO peliculas (titulo, genero, duracion, clasificacion, sinopsis, imagen_path) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, pelicula.getTitulo());
            stmt.setString(2, pelicula.getGenero());
            stmt.setInt(3, pelicula.getDuracion());
            stmt.setString(4, pelicula.getClasificacion());
            stmt.setString(5, pelicula.getSinopsis());
            stmt.setString(6, pelicula.getImagenPath());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pelicula.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar película: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(Pelicula pelicula) {
        String sql = "UPDATE peliculas SET titulo = ?, genero = ?, duracion = ?, clasificacion = ?, sinopsis = ?, imagen_path = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pelicula.getTitulo());
            stmt.setString(2, pelicula.getGenero());
            stmt.setInt(3, pelicula.getDuracion());
            stmt.setString(4, pelicula.getClasificacion());
            stmt.setString(5, pelicula.getSinopsis());
            stmt.setString(6, pelicula.getImagenPath());
            stmt.setInt(7, pelicula.getId());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar película: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "UPDATE peliculas SET activa = false WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar película: " + e.getMessage());
        }
        return false;
    }

    private Pelicula mapResultSetToPelicula(ResultSet rs) throws SQLException {
        Pelicula pelicula = new Pelicula();
        pelicula.setId(rs.getInt("id"));
        pelicula.setTitulo(rs.getString("titulo"));
        pelicula.setGenero(rs.getString("genero"));
        pelicula.setDuracion(rs.getInt("duracion"));
        pelicula.setClasificacion(rs.getString("clasificacion"));
        pelicula.setSinopsis(rs.getString("sinopsis"));
        pelicula.setActiva(rs.getBoolean("activa"));
        pelicula.setImagenPath(rs.getString("imagen_path"));
        return pelicula;
    }
}