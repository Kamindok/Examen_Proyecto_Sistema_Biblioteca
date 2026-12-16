package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.Miembro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MiembroMySQLDAO implements MiembroDAO {

    @Override
    public void guardar(Miembro miembro) throws PersistenciaException {
        String sql = "INSERT INTO miembro (rut, nombre_completo, telefono, email) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, miembro.getRut());
            sentencia.setString(2, miembro.getNombreCompleto());
            sentencia.setString(3, miembro.getTelefono());
            sentencia.setString(4, miembro.getEmail());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar miembro: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Miembro> listarTodos() throws PersistenciaException {
        List<Miembro> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, email FROM miembro";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Miembro m = new Miembro(
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("email")
                );
                lista.add(m);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar miembros: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Miembro buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, email FROM miembro WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return new Miembro(
                            resultado.getString("rut"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono"),
                            resultado.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar miembro: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void actualizar(Miembro miembro) throws PersistenciaException {
        String sql = "UPDATE miembro SET nombre_completo = ?, telefono = ?, email = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, miembro.getNombreCompleto());
            sentencia.setString(2, miembro.getTelefono());
            sentencia.setString(3, miembro.getEmail());
            sentencia.setString(4, miembro.getRut());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar miembro: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM miembro WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar miembro: " + e.getMessage(), e);
        }
    }
}