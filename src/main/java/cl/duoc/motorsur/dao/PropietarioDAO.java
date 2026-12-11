package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.model.Propietario;
import java.util.List;

public interface PropietarioDAO {

    List<Propietario> obtenerTodos() throws PersistenciaException;

    Propietario buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Propietario propietario) throws PersistenciaException;

    void actualizar(Propietario propietario) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}