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

        String codigoLimpio = material.getCodigo().trim().toUpperCase();
        material.setCodigo(codigoLimpio);

        if (materialDAO.buscarPorCodigo(codigoLimpio) != null) {
            throw new ValidacionException("Ya existe un material registrado con el código " + codigoLimpio + ".");
        }

        // C6: Todo material nuevo se registra obligatoriamente en el primer estado (DISPONIBLE)
        material.setEstado(EstadoMaterial.DISPONIBLE);
        material.setMiembroAsignado(null);
        materialDAO.guardar(material);
    }

    public List<MaterialBibliografico> listarMateriales() throws PersistenciaException {
        return materialDAO.listarTodos();
    }

    // RF4 + R1: Editar datos del material manteniendo su código y bloqueando si está RETIRADO
    public void actualizarMaterial(MaterialBibliografico material) throws ValidacionException, PersistenciaException {
        validarDatosMaterial(material);

        String codigoLimpio = material.getCodigo().trim().toUpperCase();
        MaterialBibliografico existente = materialDAO.buscarPorCodigo(codigoLimpio);
        if (existente == null) {
            throw new ValidacionException("No se encontró el material a editar.");
        }
        if (EstadoMaterial.RETIRADO.equals(existente.getEstado())) {
            throw new ValidacionException("Un material en estado RETIRADO no puede editarse.");
        }

        material.setCodigo(codigoLimpio);
        material.setEstado(existente.getEstado());
        material.setMiembroAsignado(existente.getMiembroAsignado());
        materialDAO.actualizar(material);
    }

    // RF5 + R1: Eliminar material bloqueando PRESTADO y RETIRADO
    public void eliminarMaterial(String codigo) throws ValidacionException, PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe seleccionar o indicar el código del material.");
        }
        MaterialBibliografico existente = materialDAO.buscarPorCodigo(codigo.trim().toUpperCase());
        if (existente == null) {
            throw new ValidacionException("No se encontró el material.");
        }
        if (EstadoMaterial.PRESTADO.equals(existente.getEstado()) || EstadoMaterial.RETIRADO.equals(existente.getEstado())) {
            throw new ValidacionException("No se puede eliminar un material en estado PRESTADO o RETIRADO.");
        }
        materialDAO.eliminar(existente.getCodigo());
    }

    // Préstamo de material a un miembro
    public void prestarMaterial(String codigoMaterial, String rutMiembro) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material.");
        }
        if (rutMiembro == null || rutMiembro.isBlank()) {
            throw new ValidacionException("Debe seleccionar un miembro.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim().toUpperCase());
        if (material == null) {
            throw new ValidacionException("El material seleccionado no existe.");
        }
        if (!EstadoMaterial.DISPONIBLE.equals(material.getEstado())) {
            throw new ValidacionException("El material no está disponible para préstamo (estado actual: " + material.getEstado() + ").");
        }

        Miembro miembro = miembroDAO.buscarPorRut(rutMiembro.trim());
        if (miembro == null) {
            throw new ValidacionException("El miembro seleccionado no existe.");
        }

        material.setMiembroAsignado(miembro);
        material.setEstado(EstadoMaterial.PRESTADO);
        materialDAO.actualizar(material);
    }

    // Devolución de material prestado (vuelve a DISPONIBLE y libera al miembro)
    public void devolverMaterial(String codigoMaterial) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim().toUpperCase());
        if (material == null) {
            throw new ValidacionException("El material no existe.");
        }
        if (!EstadoMaterial.PRESTADO.equals(material.getEstado())) {
            throw new ValidacionException("Solo se puede devolver un material que esté en estado PRESTADO.");
        }

        material.setMiembroAsignado(null);
        material.setEstado(EstadoMaterial.DISPONIBLE);
        materialDAO.actualizar(material);
    }

    // R1 + C3: Avance secuencial DISPONIBLE -> PRESTADO -> EN_RESTAURACION -> RETIRADO
    public void avanzarEstadoMaterial(String codigoMaterial) throws ValidacionException, PersistenciaException {
        if (codigoMaterial == null || codigoMaterial.isBlank()) {
            throw new ValidacionException("Debe seleccionar un material.");
        }

        MaterialBibliografico material = materialDAO.buscarPorCodigo(codigoMaterial.trim().toUpperCase());
        if (material == null) {
            throw new ValidacionException("El material no existe.");
        }
        if (!material.puedeAvanzarEstado()) {
            throw new ValidacionException("El material ya está en el estado final (RETIRADO) y no puede avanzar.");
        }

        String estadoActual = material.getEstado();
        if (EstadoMaterial.DISPONIBLE.equals(estadoActual)) {
            material.setEstado(EstadoMaterial.PRESTADO);
        } else if (EstadoMaterial.PRESTADO.equals(estadoActual)) {
            material.setEstado(EstadoMaterial.EN_RESTAURACION);
            material.setMiembroAsignado(null);
        } else if (EstadoMaterial.EN_RESTAURACION.equals(estadoActual)) {
            material.setEstado(EstadoMaterial.RETIRADO);
            material.setMiembroAsignado(null);
        }

        materialDAO.actualizar(material);
    }

    private void validarDatosMaterial(MaterialBibliografico material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("Los datos del material son obligatorios.");
        }
        if (material.getCodigo() == null || material.getCodigo().isBlank()) {
            throw new ValidacionException("El código del material es obligatorio.");
        }

        // C5: Formato LIB-0001 o REV-0001
        String codigo = material.getCodigo().trim().toUpperCase();
        if (!codigo.matches("^(LIB|REV)-\\d{4}$")) {
            throw new ValidacionException("El código debe tener formato LIB-0001 o REV-0001.");
        }

        if (material.getTitulo() == null || material.getTitulo().isBlank()) {
            throw new ValidacionException("El título es obligatorio.");
        }
        if (material.getAutor() == null || material.getAutor().isBlank()) {
            throw new ValidacionException("El autor es obligatorio.");
        }

        // C1 + C7: Rango de año 1900 a 2026
        if (material.getAnioPublicacion() < 1900 || material.getAnioPublicacion() > 2026) {
            throw new ValidacionException("El año de publicación debe estar entre 1900 y 2026.");
        }

        if (material instanceof Libro) {
            Libro libro = (Libro) material;
            if (!codigo.startsWith("LIB-")) {
                throw new ValidacionException("Un libro debe tener un código que comience con LIB- (ejemplo: LIB-0001).");
            }
            if (libro.getIsbn() == null || !libro.getIsbn().trim().matches("^\\d{13}$")) {
                throw new ValidacionException("El ISBN debe tener exactamente 13 dígitos numéricos.");
            }
            if (libro.getNumeroPaginas() < 10 || libro.getNumeroPaginas() > 3000) {
                throw new ValidacionException("El número de páginas debe estar entre 10 y 3000.");
            }
            if (libro.getGenero() == null || libro.getGenero().isBlank()) {
                throw new ValidacionException("Debe seleccionar un género literario.");
            }
        } else if (material instanceof Revista) {
            Revista revista = (Revista) material;
            if (!codigo.startsWith("REV-")) {
                throw new ValidacionException("Una revista debe tener un código que comience con REV- (ejemplo: REV-0001).");
            }
            if (revista.getNumeroEdicion() < 1 || revista.getNumeroEdicion() > 999) {
                throw new ValidacionException("El número de edición debe estar entre 1 y 999.");
            }
            if (revista.getPeriodicidad() == null || revista.getPeriodicidad().isBlank()) {
                throw new ValidacionException("Debe seleccionar la periodicidad de la revista.");
            }
        }
    }
}