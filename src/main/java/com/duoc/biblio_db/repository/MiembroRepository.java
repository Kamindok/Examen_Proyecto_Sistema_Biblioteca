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

        String rutLimpio = miembro.getRut().trim().toUpperCase();
        miembro.setRut(rutLimpio);

        if (miembroDAO.buscarPorRut(rutLimpio) != null) {
            throw new ValidacionException("Ya existe un miembro registrado con el RUT " + rutLimpio + ".");
        }
        miembroDAO.guardar(miembro);
    }

    public List<Miembro> listarMiembros() throws PersistenciaException {
        return miembroDAO.listarTodos();
    }

    public void actualizarMiembro(Miembro miembro) throws ValidacionException, PersistenciaException {
        validarMiembro(miembro);

        String rutLimpio = miembro.getRut().trim().toUpperCase();
        if (miembroDAO.buscarPorRut(rutLimpio) == null) {
            throw new ValidacionException("No se encontró el miembro a actualizar.");
        }

        miembro.setRut(rutLimpio);
        miembroDAO.actualizar(miembro);
    }

    public void eliminarMiembro(String rut) throws ValidacionException, PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("Debe indicar el RUT del miembro.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (miembroDAO.buscarPorRut(rutLimpio) == null) {
            throw new ValidacionException("No existe un miembro con el RUT " + rutLimpio + ".");
        }
        miembroDAO.eliminar(rutLimpio);
    }

    private void validarMiembro(Miembro miembro) throws ValidacionException {
        if (miembro == null) {
            throw new ValidacionException("Los datos del miembro son obligatorios.");
        }
        if (miembro.getRut() == null || miembro.getRut().isBlank()) {
            throw new ValidacionException("El RUT es obligatorio.");
        }
        // C4 + C7: Formato RUT 12345678-9
        if (!miembro.getRut().trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new ValidacionException("El RUT debe tener formato 12345678-9.");
        }
        if (miembro.getNombreCompleto() == null || miembro.getNombreCompleto().isBlank()) {
            throw new ValidacionException("El nombre completo es obligatorio.");
        }
        if (miembro.getTelefono() == null || !miembro.getTelefono().trim().matches("^\\d{9}$")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        if (miembro.getEmail() == null || !miembro.getEmail().contains("@") || !miembro.getEmail().contains(".")) {
            throw new ValidacionException("Debe ingresar un correo electrónico válido.");
        }
    }
}