package com.duoc.biblio_db.dao;

import com.duoc.biblio_db.exception.PersistenciaException;
import com.duoc.biblio_db.model.MaterialBibliografico;
import java.util.List;
import java.util.Optional;

public interface MaterialDAO {
    void agregar(MaterialBibliografico material) throws PersistenciaException;
    List<MaterialBibliografico> listarTodos() throws PersistenciaException;
    Optional<MaterialBibliografico> buscarPorCodigo(String codigo) throws PersistenciaException;
    void actualizar(MaterialBibliografico material) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}