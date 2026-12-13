package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialMySQLDAO implements MaterialDAO {

    private final MiembroDAO miembroDAO = new MiembroMySQLDAO();

    @Override
    public void agregar(MaterialBibliografico material) throws PersistenciaException {
        String sql = """
                INSERT INTO material_bibliografico (
                    codigo, tipo_material, titulo, autor, anio_publicacion, estado, rut_miembro,
                    isbn, numero_paginas, genero, numero_edicion, periodicidad
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, material.getCodigo());
            sentencia.setString(2, material.getTipoMaterial());
            sentencia.setString(3, material.getTitulo());
            sentencia.setString(4, material.getAutor());
            sentencia.setInt(5, material.getAnioPublicacion());
            sentencia.setString(6, material.getEstado().name());

            if (material.getMiembroAsignado() != null) {
                sentencia.setString(7, material.getMiembroAsignado().getRut());
            } else {
                sentencia.setString(7, null);
            }

            if (material instanceof Libro) {
                Libro libro = (Libro) material;
                sentencia.setString(8, libro.getIsbn());
                sentencia.setInt(9, libro.getNumeroPaginas());
                sentencia.setString(10, libro.getGenero().name());
                sentencia.setObject(11, null);
                sentencia.setString(12, null);
            } else if (material instanceof Revista) {
                Revista revista = (Revista) material;
                sentencia.setString(8, null);
                sentencia.setObject(9, null);
                sentencia.setString(10, null);
                sentencia.setInt(11, revista.getNumeroEdicion());
                sentencia.setString(12, revista.getPeriodicidad().name());
            }

            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el material en la base de datos.", e);
        }
    }

    @Override
    public List<MaterialBibliografico> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT codigo, tipo_material, titulo, autor, anio_publicacion, estado, rut_miembro,
                       isbn, numero_paginas, genero, numero_edicion, periodicidad
                FROM material_bibliografico
                ORDER BY titulo
                """;

        List<MaterialBibliografico> materiales = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                materiales.add(armarMaterial(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los materiales.", e);
        }
        return materiales;
    }

    @Override
    public Optional<MaterialBibliografico> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = """
                SELECT codigo, tipo_material, titulo, autor, anio_publicacion, estado, rut_miembro,
                       isbn, numero_paginas, genero, numero_edicion, periodicidad
                FROM material_bibliografico
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(armarMaterial(resultado));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el material por código.", e);
        }
        return Optional.empty();
    }

    @Override
    public void actualizar(MaterialBibliografico material) throws PersistenciaException {
        String sql = """
                UPDATE material_bibliografico
                SET tipo_material = ?, titulo = ?, autor = ?, anio_publicacion = ?, estado = ?, rut_miembro = ?,
                    isbn = ?, numero_paginas = ?, genero = ?, numero_edicion = ?, periodicidad = ?
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, material.getTipoMaterial());
            sentencia.setString(2, material.getTitulo());
            sentencia.setString(3, material.getAutor());
            sentencia.setInt(4, material.getAnioPublicacion());
            sentencia.setString(5, material.getEstado().name());

            if (material.getMiembroAsignado() != null) {
                sentencia.setString(6, material.getMiembroAsignado().getRut());
            } else {
                sentencia.setString(6, null);
            }

            if (material instanceof Libro) {
                Libro libro = (Libro) material;
                sentencia.setString(7, libro.getIsbn());
                sentencia.setInt(8, libro.getNumeroPaginas());
                sentencia.setString(9, libro.getGenero().name());
                sentencia.setObject(10, null);
                sentencia.setString(11, null);
            } else if (material instanceof Revista) {
                Revista revista = (Revista) material;
                sentencia.setString(7, null);
                sentencia.setObject(8, null);
                sentencia.setString(9, null);
                sentencia.setInt(10, revista.getNumeroEdicion());
                sentencia.setString(11, revista.getPeriodicidad().name());
            }

            sentencia.setString(12, material.getCodigo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el material.", e);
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
            throw new PersistenciaException("Error al eliminar el material.", e);
        }
    }

    private MaterialBibliografico armarMaterial(ResultSet resultado) throws SQLException, PersistenciaException {
        String codigo = resultado.getString("codigo");
        String tipo = resultado.getString("tipo_material");
        String titulo = resultado.getString("titulo");
        String autor = resultado.getString("autor");
        int anio = resultado.getInt("anio_publicacion");
        EstadoMaterial estado = EstadoMaterial.valueOf(resultado.getString("estado"));

        Miembro miembro = null;
        String rutMiembro = resultado.getString("rut_miembro");
        if (rutMiembro != null) {
            miembro = miembroDAO.buscarPorRut(rutMiembro).orElse(null);
        }

        if ("LIBRO".equals(tipo)) {
            return new Libro(
                    codigo, titulo, autor, anio, estado, miembro,
                    resultado.getString("isbn"),
                    resultado.getInt("numero_paginas"),
                    GeneroLiterario.valueOf(resultado.getString("genero"))
            );
        } else {
            return new Revista(
                    codigo, titulo, autor, anio, estado, miembro,
                    resultado.getInt("numero_edicion"),
                    Periodicidad.valueOf(resultado.getString("periodicidad"))
            );
        }
    }
}