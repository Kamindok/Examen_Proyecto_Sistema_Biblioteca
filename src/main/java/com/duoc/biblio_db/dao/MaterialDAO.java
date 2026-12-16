package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.MaterialBibliografico;

import java.util.List;

public interface MaterialDAO {
    void guardar(MaterialBibliografico material) throws PersistenciaException;

    List<MaterialBibliografico> listarTodos() throws PersistenciaException;

    MaterialBibliografico buscarPorCodigo(String codigo) throws PersistenciaException;

    void actualizar(MaterialBibliografico material) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}