package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.Miembro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MiembroMySQLDAO implements MiembroDAO {

    @Override
    public void agregar(Miembro miembro) throws PersistenciaException {
        String sql = "INSERT INTO miembro (rut, nombre_completo, telefono, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, miembro.getRut());
            ps.setString(2, miembro.getNombreCompleto());
            ps.setString(3, miembro.getTelefono());
            ps.setString(4, miembro.getEmail());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el miembro en la base de datos.", e);
        }
    }

    @Override
    public List<Miembro> listarTodos() throws PersistenciaException {
        List<Miembro> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, email FROM miembro ORDER BY nombre_completo ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearMiembro(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los miembros desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public Optional<Miembro> buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, email FROM miembro WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearMiembro(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el miembro por RUT.", e);
        }
        return Optional.empty();
    }

    @Override
    public void actualizar(Miembro miembro) throws PersistenciaException {
        String sql = "UPDATE miembro SET nombre_completo = ?, telefono = ?, email = ? WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, miembro.getNombreCompleto());
            ps.setString(2, miembro.getTelefono());
            ps.setString(3, miembro.getEmail());
            ps.setString(4, miembro.getRut());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar los datos del miembro.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM miembro WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el miembro de la base de datos.", e);
        }
    }

    private Miembro mapearMiembro(ResultSet rs) throws SQLException {
        return new Miembro(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("email")
        );
    }
}