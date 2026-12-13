package com.duoc.biblio_db.repository;

import com.duoc.biblio_db.dao.MaterialDAO;
import com.duoc.biblio_db.dao.MaterialMySQLDAO;
import com.duoc.biblio_db.dao.MiembroDAO;
import com.duoc.biblio_db.dao.MiembroMySQLDAO;
import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.*;

import java.util.List;
import java.util.Optional;

public class MaterialRepository {

    private final MaterialDAO materialDAO = new MaterialMySQLDAO();
    private final MiembroDAO miembroDAO = new MiembroMySQLDAO();

    public void registrarMaterial(MaterialBibliografico material) throws ValidacionException, PersistenciaException {
        validarMaterial(material);

        if (materialDAO.buscarPorCodigo(material.getCodigo().trim()).isPresent()) {
            throw new ValidacionException("Ya existe un material con el código " + material.getCodigo() + ".");
        }

        materialDAO.agregar(material);
    }

    public List<MaterialBibliografico> listarMateriales() throws PersistenciaException {
        return materialDAO.listarTodos();
    }

    public Optional<MaterialBibliografico> buscarPorCodigo(String codigo) throws ValidacionException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe ingresar un código para buscar el material.");
        }
        return materialDAO.buscarPorCodigo(codigo.trim());
    }

    public void actualizarMaterial(MaterialBibliografico material) throws ValidacionException, PersistenciaException {
        validarMaterial(material);

        if (materialDAO.buscarPorCodigo(material.getCodigo().trim()).isEmpty()) {
            throw new ValidacionException("No se encontró el material con código " + material.getCodigo() + ".");
        }

        materialDAO.actualizar(material);
    }

    public void eliminarMaterial(String codigo) throws ValidacionException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material válido para eliminar.");
        }

        Optional<MaterialBibliografico> existente = materialDAO.buscarPorCodigo(codigo.trim());
        if (existente.isEmpty()) {
            throw new ValidacionException("El material con código " + codigo + " no existe.");
        }
        if (existente.get().getEstado() == EstadoMaterial.PRESTADO) {
            throw new ValidacionException("No se puede eliminar un material que actualmente está PRESTADO.");
        }

        materialDAO.eliminar(codigo.trim());
    }

    public void prestarMaterial(String codigoMaterial, String rutMiembro) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material para prestar.");
        }
        if (rutMiembro == null || rutMiembro.isBlank()) {
            throw new ValidacionException("Debe seleccionar un miembro para realizar el préstamo.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim())
                .orElseThrow(() -> new ValidacionException("El material seleccionado no existe."));

        if (material.getEstado() != EstadoMaterial.DISPONIBLE) {
            throw new ValidacionException("El material no está disponible para préstamo (estado actual: " + material.getEstado() + ").");
        }

        Miembro miembro = miembroDAO.buscarPorRut(rutMiembro.trim())
                .orElseThrow(() -> new ValidacionException("El miembro con RUT " + rutMiembro + " no está registrado."));

        material.setMiembroAsignado(miembro);
        material.setEstado(EstadoMaterial.PRESTADO);
        materialDAO.actualizar(material);
    }

    public void devolverMaterial(String codigoMaterial) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material para devolver.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim())
                .orElseThrow(() -> new ValidacionException("El material seleccionado no existe."));

        if (material.getEstado() != EstadoMaterial.PRESTADO) {
            throw new ValidacionException("Solo se pueden devolver materiales que estén en estado PRESTADO.");
        }

        material.setMiembroAsignado(null);
        material.setEstado(EstadoMaterial.DISPONIBLE);
        materialDAO.actualizar(material);
    }

    public void avanzarEstadoMaterial(String codigoMaterial) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim())
                .orElseThrow(() -> new ValidacionException("El material seleccionado no existe."));

        material.avanzarEstado();
        if (material.getEstado() != EstadoMaterial.PRESTADO) {
            material.setMiembroAsignado(null);
        }
        materialDAO.actualizar(material);
    }

    private void validarMaterial(MaterialBibliografico material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("Los datos del material no pueden estar vacíos.");
        }
        if (material.getCodigo() == null || material.getCodigo().isBlank()) {
            throw new ValidacionException("El código del material es obligatorio.");
        }
        if (material.getTitulo() == null || material.getTitulo().isBlank()) {
            throw new ValidacionException("El título del material es obligatorio.");
        }
        if (material.getAutor() == null || material.getAutor().isBlank()) {
            throw new ValidacionException("El autor del material es obligatorio.");
        }
        if (material.getAnioPublicacion() <= 0) {
            throw new ValidacionException("El año de publicación debe ser mayor a 0.");
        }

        if (material instanceof Libro) {
            Libro libro = (Libro) material;
            if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
                throw new ValidacionException("El ISBN del libro es obligatorio.");
            }
            if (libro.getNumeroPaginas() <= 0) {
                throw new ValidacionException("El número de páginas debe ser mayor a 0.");
            }
            if (libro.getGenero() == null) {
                throw new ValidacionException("Debe seleccionar un género literario.");
            }
        } else if (material instanceof Revista) {
            Revista revista = (Revista) material;
            if (revista.getNumeroEdicion() <= 0) {
                throw new ValidacionException("El número de edición debe ser mayor a 0.");
            }
            if (revista.getPeriodicidad() == null) {
                throw new ValidacionException("Debe seleccionar la periodicidad de la revista.");
            }
        }
    }
}