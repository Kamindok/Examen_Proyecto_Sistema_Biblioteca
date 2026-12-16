package com.duoc.biblio_db.repository;

import com.duoc.biblio_db.dao.MaterialDAO;
import com.duoc.biblio_db.dao.MaterialMySQLDAO;
import com.duoc.biblio_db.dao.MiembroDAO;
import com.duoc.biblio_db.dao.MiembroMySQLDAO;
import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.EstadoMaterial;
import com.duoc.biblio_db.model.Libro;
import com.duoc.biblio_db.model.MaterialBibliografico;
import com.duoc.biblio_db.model.Miembro;
import com.duoc.biblio_db.model.Revista;

import java.util.List;

public class MaterialRepository {

    private final MaterialDAO materialDAO = new MaterialMySQLDAO();
    private final MiembroDAO miembroDAO = new MiembroMySQLDAO();

    public void registrarMaterial(MaterialBibliografico material) throws ValidacionException, PersistenciaException {
        validarDatosMaterial(material);

        if (materialDAO.buscarPorCodigo(material.getCodigo().trim()) != null) {
            throw new ValidacionException("Ya existe un material con el código " + material.getCodigo());
        }

        if (material.getEstado() == null || material.getEstado().isBlank()) {
            material.setEstado(EstadoMaterial.DISPONIBLE);
        }
        materialDAO.guardar(material);
    }

    public List<MaterialBibliografico> listarMateriales() throws PersistenciaException {
        return materialDAO.listarTodos();
    }

    public void eliminarMaterial(String codigo) throws ValidacionException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe indicar el código del material.");
        }
        MaterialBibliografico existente = materialDAO.buscarPorCodigo(codigo.trim());
        if (existente == null) {
            throw new ValidacionException("No se encontró el material.");
        }
        if (EstadoMaterial.PRESTADO.equals(existente.getEstado())) {
            throw new ValidacionException("No se puede eliminar un material que está prestado.");
        }
        materialDAO.eliminar(codigo.trim());
    }

    public void prestarMaterial(String codigoMaterial, String rutMiembro) throws ValidacionException, PersistenciaException {
        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial);
        if (material == null) {
            throw new ValidacionException("El material no existe.");
        }
        if (!EstadoMaterial.DISPONIBLE.equals(material.getEstado())) {
            throw new ValidacionException("El material no está disponible para préstamo.");
        }

        Miembro miembro = miembroDAO.buscarPorRut(rutMiembro);

        if (miembro == null) {
            throw new ValidacionException("El miembro seleccionado no existe.");
        }

        material.setMiembroAsignado(miembro);
        material.setEstado(EstadoMaterial.PRESTADO);
        materialDAO.actualizar(material);
    }

    public void devolverMaterial(String codigoMaterial) throws ValidacionException, PersistenciaException {
        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial);
        if (material == null) {
            throw new ValidacionException("El material no existe.");
        }
        if (!EstadoMaterial.PRESTADO.equals(material.getEstado())) {
            throw new ValidacionException("Este material no se encuentra prestado.");
        }

        material.setMiembroAsignado(null);
        material.setEstado(EstadoMaterial.DISPONIBLE);
        materialDAO.actualizar(material);
    }

    private void validarDatosMaterial(MaterialBibliografico material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("Los datos del material son obligatorios.");
        }
        if (material.getCodigo() == null || material.getCodigo().isBlank()) {
            throw new ValidacionException("El código es obligatorio.");
        }
        if (material.getTitulo() == null || material.getTitulo().isBlank()) {
            throw new ValidacionException("El título es obligatorio.");
        }
        if (material.getAutor() == null || material.getAutor().isBlank()) {
            throw new ValidacionException("El autor es obligatorio.");
        }
        if (material.getAnioPublicacion() <= 0) {
            throw new ValidacionException("El año de publicación debe ser mayor a cero.");
        }

        if (material instanceof Libro) {
            Libro libro = (Libro) material;
            if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
                throw new ValidacionException("El ISBN del libro es obligatorio.");
            }
            if (libro.getNumeroPaginas() <= 0) {
                throw new ValidacionException("El número de páginas debe ser mayor a cero.");
            }
            if (libro.getGenero() == null || libro.getGenero().isBlank()) {
                throw new ValidacionException("Debe seleccionar un género literario.");
            }
        } else if (material instanceof Revista) {
            Revista revista = (Revista) material;
            if (revista.getNumeroEdicion() <= 0) {
                throw new ValidacionException("El número de edición debe ser mayor a cero.");
            }
            if (revista.getPeriodicidad() == null || revista.getPeriodicidad().isBlank()) {
                throw new ValidacionException("Debe seleccionar la periodicidad de la revista.");
            }
        }
    }
}