package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.conexion.ConexionBD;
import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.Motocicleta;
import cl.duoc.motorsur.model.Propietario;
import cl.duoc.motorsur.model.Vehiculo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SQLVehiculoDAO implements VehiculoDAO {

    public static final String SQL_INSERT_VEHICULO =
            "INSERT INTO vehiculo (patente, marca, modelo, anio, tipo_vehiculo, estado, rut_propietario, fecha_ingreso) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    public static final String SQL_INSERT_AUTO =
            "INSERT INTO auto (patente, cantidad_puertas, tipo_combustible) VALUES (?, ?, ?)";
    public static final String SQL_INSERT_MOTO =
            "INSERT INTO motocicleta (patente, cilindrada, tipo_moto) VALUES (?, ?, ?)";
    public static final String SQL_INSERT_CAMION =
            "INSERT INTO camion (patente, capacidad_toneladas, cantidad_ejes) VALUES (?, ?, ?)";

    public static final String SQL_UPDATE_VEHICULO =
            "UPDATE vehiculo SET marca = ?, modelo = ?, anio = ?, estado = ?, rut_propietario = ? WHERE patente = ?";
    public static final String SQL_UPDATE_AUTO =
            "UPDATE auto SET cantidad_puertas = ?, tipo_combustible = ? WHERE patente = ?";
    public static final String SQL_UPDATE_MOTO =
            "UPDATE motocicleta SET cilindrada = ?, tipo_moto = ? WHERE patente = ?";
    public static final String SQL_UPDATE_CAMION =
            "UPDATE camion SET capacidad_toneladas = ?, cantidad_ejes = ? WHERE patente = ?";

    public static final String SQL_DELETE_VEHICULO = "DELETE FROM vehiculo WHERE patente = ?";
    public static final String SQL_COUNT_ACTIVOS = "SELECT COUNT(*) FROM vehiculo WHERE rut_propietario = ? AND estado <> 'ENTREGADO'";
    public static final String SQL_EXISTS_PATENTE = "SELECT 1 FROM vehiculo WHERE patente = ?";

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        return obtenerFiltrados("", "TODOS", "TODOS");
    }

    @Override
    public List<Vehiculo> obtenerFiltrados(String textoBusqueda, String tipoFiltro, String estadoFiltro) throws PersistenciaException {
        ArrayList<Vehiculo> listaVehiculos = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT v.patente, v.marca, v.modelo, v.anio, v.tipo_vehiculo, v.estado, v.fecha_ingreso, " +
                        "p.rut, p.nombre, p.telefono, p.correo, " +
                        "a.cantidad_puertas, a.tipo_combustible, " +
                        "m.cilindrada, m.tipo_moto, " +
                        "c.capacidad_toneladas, c.cantidad_ejes " +
                        "FROM vehiculo v " +
                        "INNER JOIN propietario p ON v.rut_propietario = p.rut " +
                        "LEFT JOIN auto a ON v.patente = a.patente " +
                        "LEFT JOIN motocicleta m ON v.patente = m.patente " +
                        "LEFT JOIN camion c ON v.patente = c.patente " +
                        "WHERE 1=1 "
        );

        ArrayList<Object> parametros = new ArrayList<>();

        if (textoBusqueda != null && !textoBusqueda.trim().isEmpty()) {
            sql.append("AND (v.patente LIKE ? OR v.marca LIKE ? OR v.modelo LIKE ? OR p.nombre LIKE ?) ");
            String patron = "%" + textoBusqueda.trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }

        if (tipoFiltro != null && !tipoFiltro.isEmpty() && !tipoFiltro.equals("TODOS")) {
            sql.append("AND v.tipo_vehiculo = ? ");
            parametros.add(tipoFiltro);
        }

        if (estadoFiltro != null && !estadoFiltro.isEmpty() && !estadoFiltro.equals("TODOS")) {
            sql.append("AND v.estado = ? ");
            parametros.add(estadoFiltro);
        }

        sql.append("ORDER BY v.fecha_ingreso DESC, v.patente ASC");

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Propietario prop = new Propietario(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );

                    String patente = rs.getString("patente");
                    String marca = rs.getString("marca");
                    String modelo = rs.getString("modelo");
                    int anio = rs.getInt("anio");
                    String tipo = rs.getString("tipo_vehiculo");
                    String estado = rs.getString("estado");
                    Date fechaSql = rs.getDate("fecha_ingreso");
                    LocalDate fechaIngreso = (fechaSql != null) ? fechaSql.toLocalDate() : LocalDate.now();

                    Vehiculo nuevoVehiculo;
                    if ("AUTO".equals(tipo)) {
                        nuevoVehiculo = new Auto(patente, marca, modelo, anio, estado, prop, fechaIngreso,
                                rs.getInt("cantidad_puertas"), rs.getString("tipo_combustible"));
                    } else if ("MOTOCICLETA".equals(tipo)) {
                        nuevoVehiculo = new Motocicleta(patente, marca, modelo, anio, estado, prop, fechaIngreso,
                                rs.getInt("cilindrada"), rs.getString("tipo_moto"));
                    } else {
                        nuevoVehiculo = new Camion(patente, marca, modelo, anio, estado, prop, fechaIngreso,
                                rs.getDouble("capacidad_toneladas"), rs.getInt("cantidad_ejes"));
                    }
                    listaVehiculos.add(nuevoVehiculo);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los vehículos.", e);
        }
        return listaVehiculos;
    }

    @Override
    public int contarActivosPorPropietario(String rutPropietario) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_COUNT_ACTIVOS)) {
            ps.setString(1, rutPropietario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el límite de vehículos del propietario.", e);
        }
        return 0;
    }

    @Override
    public boolean existePatente(String patente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTS_PATENTE)) {
            ps.setString(1, patente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar si existe la patente.", e);
        }
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            try {
                con.setAutoCommit(false);

                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_VEHICULO)) {
                    ps.setString(1, vehiculo.getPatente());
                    ps.setString(2, vehiculo.getMarca());
                    ps.setString(3, vehiculo.getModelo());
                    ps.setInt(4, vehiculo.getAnio());
                    ps.setString(5, vehiculo.getTipoVehiculo());
                    ps.setString(6, vehiculo.getEstado());
                    ps.setString(7, vehiculo.getPropietario().getRut());
                    ps.setDate(8, Date.valueOf(vehiculo.getFechaIngreso()));
                    ps.executeUpdate();
                }

                if (vehiculo instanceof Auto) {
                    Auto auto = (Auto) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_AUTO)) {
                        ps.setString(1, auto.getPatente());
                        ps.setInt(2, auto.getCantidadPuertas());
                        ps.setString(3, auto.getTipoCombustible());
                        ps.executeUpdate();
                    }
                } else if (vehiculo instanceof Motocicleta) {
                    Motocicleta moto = (Motocicleta) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_MOTO)) {
                        ps.setString(1, moto.getPatente());
                        ps.setInt(2, moto.getCilindrada());
                        ps.setString(3, moto.getTipoMoto());
                        ps.executeUpdate();
                    }
                } else if (vehiculo instanceof Camion) {
                    Camion camion = (Camion) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_CAMION)) {
                        ps.setString(1, camion.getPatente());
                        ps.setDouble(2, camion.getCapacidadToneladas());
                        ps.setInt(3, camion.getCantidadEjes());
                        ps.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el vehículo.", e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            try {
                con.setAutoCommit(false);

                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_VEHICULO)) {
                    ps.setString(1, vehiculo.getMarca());
                    ps.setString(2, vehiculo.getModelo());
                    ps.setInt(3, vehiculo.getAnio());
                    ps.setString(4, vehiculo.getEstado());
                    ps.setString(5, vehiculo.getPropietario().getRut());
                    ps.setString(6, vehiculo.getPatente());
                    ps.executeUpdate();
                }

                if (vehiculo instanceof Auto) {
                    Auto auto = (Auto) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_AUTO)) {
                        ps.setInt(1, auto.getCantidadPuertas());
                        ps.setString(2, auto.getTipoCombustible());
                        ps.setString(3, auto.getPatente());
                        ps.executeUpdate();
                    }
                } else if (vehiculo instanceof Motocicleta) {
                    Motocicleta moto = (Motocicleta) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_MOTO)) {
                        ps.setInt(1, moto.getCilindrada());
                        ps.setString(2, moto.getTipoMoto());
                        ps.setString(3, moto.getPatente());
                        ps.executeUpdate();
                    }
                } else if (vehiculo instanceof Camion) {
                    Camion camion = (Camion) vehiculo;
                    try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_CAMION)) {
                        ps.setDouble(1, camion.getCapacidadToneladas());
                        ps.setInt(2, camion.getCantidadEjes());
                        ps.setString(3, camion.getPatente());
                        ps.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el vehículo.", e);
        }
    }

    @Override
    public void eliminar(String patente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE_VEHICULO)) {
            ps.setString(1, patente);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el vehículo.", e);
        }
    }
}