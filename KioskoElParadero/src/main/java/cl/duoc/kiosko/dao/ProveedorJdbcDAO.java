package cl.duoc.kiosko.dao;

import cl.duoc.kiosko.conexion.ConexionBD;
import cl.duoc.kiosko.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// DAO de proveedores con MySQL
public class ProveedorJdbcDAO implements ProveedorDAO {

    @Override
    public boolean existeRut(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM proveedor WHERE rut = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            ResultSet rs = sentencia.executeQuery();
            rs.next();
            int cantidad = rs.getInt(1);
            rs.close();
            return cantidad > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el proveedor.", e);
        }
    }

    @Override
    public void insertar(Proveedor proveedor) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, proveedor.getRut());
            sentencia.setString(2, proveedor.getNombre());
            sentencia.setString(3, proveedor.getTelefono());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el proveedor.", e);
        }
    }
}
