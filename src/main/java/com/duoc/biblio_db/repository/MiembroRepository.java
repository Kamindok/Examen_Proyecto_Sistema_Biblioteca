package com.duoc.biblio_db.repository;

import com.duoc.biblio_db.dao.MiembroDAO;
import com.duoc.biblio_db.dao.MiembroMySQLDAO;
import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.Miembro;

import java.util.List;
import java.util.Optional;

public class MiembroRepository {

    private final MiembroDAO miembroDAO = new MiembroMySQLDAO();

    public void registrarMiembro(Miembro miembro) throws ValidacionException, PersistenciaException {
        validarMiembro(miembro);

        if (miembroDAO.buscarPorRut(miembro.getRut().trim()).isPresent()) {
            throw new ValidacionException("Ya existe un miembro registrado con el RUT " + miembro.getRut() + ".");
        }

        miembroDAO.agregar(miembro);
    }

    public List<Miembro> listarMiembros() throws PersistenciaException {
        return miembroDAO.listarTodos();
    }

    public Optional<Miembro> buscarPorRut(String rut) throws ValidacionException, PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("Debe ingresar un RUT para realizar la búsqueda.");
        }
        return miembroDAO.buscarPorRut(rut.trim());
    }

    public void actualizarMiembro(Miembro miembro) throws ValidacionException, PersistenciaException {
        validarMiembro(miembro);

        if (miembroDAO.buscarPorRut(miembro.getRut().trim()).isEmpty()) {
            throw new ValidacionException("No se encontró un miembro con el RUT " + miembro.getRut() + " para actualizar.");
        }

        miembroDAO.actualizar(miembro);
    }

    public void eliminarMiembro(String rut) throws ValidacionException, PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("Debe seleccionar un miembro válido para eliminar.");
        }

        if (miembroDAO.buscarPorRut(rut.trim()).isEmpty()) {
            throw new ValidacionException("El miembro con RUT " + rut + " no existe en la base de datos.");
        }

        miembroDAO.eliminar(rut.trim());
    }

    private void validarMiembro(Miembro miembro) throws ValidacionException {
        if (miembro == null) {
            throw new ValidacionException("Los datos del miembro no pueden estar nulos.");
        }
        if (miembro.getRut() == null || miembro.getRut().isBlank()) {
            throw new ValidacionException("El RUT del miembro es obligatorio.");
        }
        if (miembro.getNombreCompleto() == null || miembro.getNombreCompleto().isBlank()) {
            throw new ValidacionException("El nombre completo del miembro es obligatorio.");
        }
        if (miembro.getTelefono() == null || miembro.getTelefono().isBlank()) {
            throw new ValidacionException("El teléfono del miembro es obligatorio.");
        }
        if (miembro.getEmail() == null || miembro.getEmail().isBlank() || !miembro.getEmail().contains("@")) {
            throw new ValidacionException("Debe ingresar un correo electrónico válido.");
        }
    }
}