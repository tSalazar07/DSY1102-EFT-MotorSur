package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.model.Vehiculo;
import java.util.List;

public interface VehiculoDAO {

    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    List<Vehiculo> obtenerFiltrados(String textoBusqueda, String tipoFiltro, String estadoFiltro) throws PersistenciaException;

    int contarActivosPorPropietario(String rutPropietario) throws PersistenciaException;

    boolean existePatente(String patente) throws PersistenciaException;

    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminar(String patente) throws PersistenciaException;
}