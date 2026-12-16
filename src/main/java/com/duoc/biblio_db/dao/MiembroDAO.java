package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.Miembro;

import java.util.List;

public interface MiembroDAO {
    void guardar(Miembro miembro) throws PersistenciaException;
    List<Miembro> listarTodos() throws PersistenciaException;
    Miembro buscarPorRut(String rut) throws PersistenciaException;
    void actualizar(Miembro miembro) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}