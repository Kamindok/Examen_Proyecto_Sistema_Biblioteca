package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.Miembro;
import java.util.List;
import java.util.Optional;

public interface MiembroDAO {
    void agregar(Miembro miembro) throws PersistenciaException;
    List<Miembro> listarTodos() throws PersistenciaException;
    Optional<Miembro> buscarPorId(int id) throws PersistenciaException;
    Optional<Miembro> buscarPorRut(String rut) throws PersistenciaException;
    void actualizar(Miembro miembro) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}