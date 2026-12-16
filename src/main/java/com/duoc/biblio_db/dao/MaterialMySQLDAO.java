package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.Libro;
import com.duoc.biblio_db.model.MaterialBibliografico;
import com.duoc.biblio_db.model.Miembro;
import com.duoc.biblio_db.model.Revista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaterialMySQLDAO implements MaterialDAO {

    @Override
    public void guardar(MaterialBibliografico material) throws PersistenciaException {
        String sql = "INSERT INTO material_bibliografico " +
                "(codigo, tipo_material, titulo, autor, anio_publicacion, estado, rut_miembro, isbn, numero_paginas, genero, numero_edicion, periodicidad) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, material.getCodigo());
            sentencia.setString(2, material.getTipoMaterial());
            sentencia.setString(3, material.getTitulo());
            sentencia.setString(4, material.getAutor());
            sentencia.setInt(5, material.getAnioPublicacion());
            sentencia.setString(6, material.getEstado());

            if (material.getMiembroAsignado() != null) {
                sentencia.setString(7, material.getMiembroAsignado().getRut());
            } else {
                sentencia.setNull(7, Types.VARCHAR);
            }

            if (material instanceof Libro) {
                Libro libro = (Libro) material;
                sentencia.setString(8, libro.getIsbn());
                sentencia.setInt(9, libro.getNumeroPaginas());
                sentencia.setString(10, libro.getGenero());
                sentencia.setNull(11, Types.INTEGER);
                sentencia.setNull(12, Types.VARCHAR);
            } else if (material instanceof Revista) {
                Revista revista = (Revista) material;
                sentencia.setNull(8, Types.VARCHAR);
                sentencia.setNull(9, Types.INTEGER);
                sentencia.setNull(10, Types.VARCHAR);
                sentencia.setInt(11, revista.getNumeroEdicion());
                sentencia.setString(12, revista.getPeriodicidad());
            }

            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar material en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MaterialBibliografico> listarTodos() throws PersistenciaException {
        List<MaterialBibliografico> lista = new ArrayList<>();
        String sql = "SELECT m.*, mb.nombre_completo, mb.telefono, mb.email " +
                "FROM material_bibliografico m " +
                "LEFT JOIN miembro mb ON m.rut_miembro = mb.rut";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapearMaterial(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar materiales: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public MaterialBibliografico buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT m.*, mb.nombre_completo, mb.telefono, mb.email " +
                "FROM material_bibliografico m " +
                "LEFT JOIN miembro mb ON m.rut_miembro = mb.rut " +
                "WHERE m.codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearMaterial(resultado);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar material: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void actualizar(MaterialBibliografico material) throws PersistenciaException {
        String sql = "UPDATE material_bibliografico SET " +
                "titulo = ?, autor = ?, anio_publicacion = ?, estado = ?, rut_miembro = ?, " +
                "isbn = ?, numero_paginas = ?, genero = ?, numero_edicion = ?, periodicidad = ? " +
                "WHERE codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, material.getTitulo());
            sentencia.setString(2, material.getAutor());
            sentencia.setInt(3, material.getAnioPublicacion());
            sentencia.setString(4, material.getEstado());

            if (material.getMiembroAsignado() != null) {
                sentencia.setString(5, material.getMiembroAsignado().getRut());
            } else {
                sentencia.setNull(5, Types.VARCHAR);
            }

            if (material instanceof Libro) {
                Libro libro = (Libro) material;
                sentencia.setString(6, libro.getIsbn());
                sentencia.setInt(7, libro.getNumeroPaginas());
                sentencia.setString(8, libro.getGenero());
                sentencia.setNull(9, Types.INTEGER);
                sentencia.setNull(10, Types.VARCHAR);
            } else if (material instanceof Revista) {
                Revista revista = (Revista) material;
                sentencia.setNull(6, Types.VARCHAR);
                sentencia.setNull(7, Types.INTEGER);
                sentencia.setNull(8, Types.VARCHAR);
                sentencia.setInt(9, revista.getNumeroEdicion());
                sentencia.setString(10, revista.getPeriodicidad());
            }

            sentencia.setString(11, material.getCodigo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar material: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM material_bibliografico WHERE codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar material: " + e.getMessage(), e);
        }
    }

    private MaterialBibliografico mapearMaterial(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_material");
        String titulo = rs.getString("titulo");
        String autor = rs.getString("autor");
        int anio = rs.getInt("anio_publicacion");
        String estado = rs.getString("estado");

        Miembro miembro = null;
        String rutMiembro = rs.getString("rut_miembro");
        if (rutMiembro != null) {
            miembro = new Miembro(
                    rutMiembro,
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("email")
            );
        }

        if ("LIBRO".equals(tipo)) {
            return new Libro(
                    codigo,
                    titulo,
                    autor,
                    anio,
                    estado,
                    miembro,
                    rs.getString("isbn"),
                    rs.getInt("numero_paginas"),
                    rs.getString("genero")
            );
        } else {
            return new Revista(
                    codigo,
                    titulo,
                    autor,
                    anio,
                    estado,
                    miembro,
                    rs.getInt("numero_edicion"),
                    rs.getString("periodicidad")
            );
        }
    }
}