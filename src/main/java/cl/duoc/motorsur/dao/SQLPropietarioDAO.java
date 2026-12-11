package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.conexion.ConexionBD;
import cl.duoc.motorsur.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SQLPropietarioDAO implements PropietarioDAO {

    public static final String SQL_SELECT_ALL = "SELECT rut, nombre, telefono, correo FROM propietario ORDER BY nombre ASC";
    public static final String SQL_SELECT_BY_RUT = "SELECT rut, nombre, telefono, correo FROM propietario WHERE rut = ?";
    public static final String SQL_INSERT = "INSERT INTO propietario (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";
    public static final String SQL_UPDATE = "UPDATE propietario SET nombre = ?, telefono = ?, correo = ? WHERE rut = ?";
    public static final String SQL_DELETE = "DELETE FROM propietario WHERE rut = ?";

    @Override
    public List<Propietario> obtenerTodos() throws PersistenciaException {
        ArrayList<Propietario> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Propietario(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los propietarios.", e);
        }
        return lista;
    }

    @Override
    public Propietario buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_BY_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Propietario(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el propietario por RUT.", e);
        }
        return null;
    }

    @Override
    public void insertar(Propietario propietario) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, propietario.getRut());
            ps.setString(2, propietario.getNombre());
            ps.setString(3, propietario.getTelefono());
            ps.setString(4, propietario.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el propietario. Verifique que el RUT no esté duplicado.", e);
        }
    }

    @Override
    public void actualizar(Propietario propietario) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, propietario.getNombre());
            ps.setString(2, propietario.getTelefono());
            ps.setString(3, propietario.getCorreo());
            ps.setString(4, propietario.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el propietario.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se puede eliminar el propietario porque tiene vehículos asociados.", e);
        }
    }
}