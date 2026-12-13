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
        String sql = """
                INSERT INTO miembro (
                    rut, nombre_completo, telefono, email
                ) VALUES (?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, miembro.getRut());
            sentencia.setString(2, miembro.getNombreCompleto());
            sentencia.setString(3, miembro.getTelefono());
            sentencia.setString(4, miembro.getEmail());

            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el miembro en la base de datos.", e);
        }
    }

    @Override
    public List<Miembro> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono, email
                FROM miembro
                ORDER BY nombre_completo
                """;

        List<Miembro> miembros = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Miembro miembro = new Miembro(
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("email")
                );
                miembros.add(miembro);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los miembros desde la base de datos.", e);
        }
        return miembros;
    }

    @Override
    public Optional<Miembro> buscarPorRut(String rut) throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono, email
                FROM miembro
                WHERE rut = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Miembro miembro = new Miembro(
                            resultado.getString("rut"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono"),
                            resultado.getString("email")
                    );
                    return Optional.of(miembro);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el miembro por RUT.", e);
        }
        return Optional.empty();
    }

    @Override
    public void actualizar(Miembro miembro) throws PersistenciaException {
        String sql = """
                UPDATE miembro
                SET nombre_completo = ?, telefono = ?, email = ?
                WHERE rut = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, miembro.getNombreCompleto());
            sentencia.setString(2, miembro.getTelefono());
            sentencia.setString(3, miembro.getEmail());
            sentencia.setString(4, miembro.getRut());

            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar los datos del miembro.", e);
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
            throw new PersistenciaException("Error al eliminar el miembro de la base de datos.", e);
        }
    }
}