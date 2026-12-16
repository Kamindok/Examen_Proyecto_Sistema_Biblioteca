package com.duoc.biblio_db.repository;

import com.duoc.biblio_db.dao.MiembroDAO;
import com.duoc.biblio_db.dao.MiembroMySQLDAO;
import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.exception.ValidacionException;
import com.duoc.biblio_db.model.Miembro;

import java.util.List;

public class MiembroRepository {

    private final MiembroDAO miembroDAO = new MiembroMySQLDAO();

    public void registrarMiembro(Miembro miembro) throws ValidacionException, PersistenciaException {
        validarMiembro(miembro);

        if (miembroDAO.buscarPorRut(miembro.getRut().trim()) != null) {
            throw new ValidacionException("Ya existe un miembro registrado con ese RUT.");
        }
        miembroDAO.guardar(miembro);
    }

    public List<Miembro> listarMiembros() throws PersistenciaException {
        return miembroDAO.listarTodos();
    }

    public void actualizarMiembro(Miembro miembro) throws ValidacionException, PersistenciaException {
        validarMiembro(miembro);

        if (miembroDAO.buscarPorRut(miembro.getRut().trim()) == null) {
            throw new ValidacionException("No se encontró el miembro a actualizar.");
        }
        miembroDAO.actualizar(miembro);
    }

    public void eliminarMiembro(String rut) throws ValidacionException, PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("Debe indicar el RUT del miembro.");
        }
        if (miembroDAO.buscarPorRut(rut.trim()) == null) {
            throw new ValidacionException("No existe un miembro con ese RUT.");
        }
        miembroDAO.eliminar(rut.trim());
    }

    private void validarMiembro(Miembro miembro) throws ValidacionException {
        if (miembro == null) {
            throw new ValidacionException("Los datos del miembro son obligatorios.");
        }
        if (miembro.getRut() == null || miembro.getRut().isBlank()) {
            throw new ValidacionException("El RUT es obligatorio.");
        }
        if (miembro.getNombreCompleto() == null || miembro.getNombreCompleto().isBlank()) {
            throw new ValidacionException("El nombre completo es obligatorio.");
        }
        if (miembro.getTelefono() == null || miembro.getTelefono().isBlank()) {
            throw new ValidacionException("El teléfono es obligatorio.");
        }
        if (miembro.getEmail() == null || !miembro.getEmail().contains("@")) {
            throw new ValidacionException("Debe ingresar un correo válido.");
        }
    }
}