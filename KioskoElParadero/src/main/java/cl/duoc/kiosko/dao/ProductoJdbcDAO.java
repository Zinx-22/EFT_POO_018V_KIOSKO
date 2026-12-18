package cl.duoc.kiosko.dao;

import cl.duoc.kiosko.conexion.ConexionBD;
import cl.duoc.kiosko.model.Bebida;
import cl.duoc.kiosko.model.Golosina;
import cl.duoc.kiosko.model.Lacteo;
import cl.duoc.kiosko.model.Producto;
import cl.duoc.kiosko.model.Proveedor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO de productos con MySQL. Usamos ? en el SQL para no pegar los datos directo en el texto.
public class ProductoJdbcDAO implements ProductoDAO {

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        // JOIN para traer cada producto con los datos de su proveedor
        String sql = "SELECT p.*, pr.nombre AS nombre_proveedor, pr.telefono "
                + "FROM producto p JOIN proveedor pr ON p.rut_proveedor = pr.rut "
                + "ORDER BY p.codigo";
        List<Producto> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            ResultSet rs = sentencia.executeQuery();
            while (rs.next()) {
                lista.add(crearProducto(rs));
            }
            rs.close();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la lista de productos.", e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            ResultSet rs = sentencia.executeQuery();
            rs.next();
            int cantidad = rs.getInt(1);
            rs.close();
            return cantidad > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar el codigo.", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        String sql = "INSERT INTO producto (id_tipo, nombre, marca, costo, stock, estado, rut_proveedor, "
                + "volumen_ml, envase, peso_gramos, categoria, subtipo, fecha_vencimiento, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            llenarDatos(sentencia, producto);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        String sql = "UPDATE producto SET id_tipo = ?, nombre = ?, marca = ?, costo = ?, stock = ?, estado = ?, "
                + "rut_proveedor = ?, volumen_ml = ?, envase = ?, peso_gramos = ?, categoria = ?, subtipo = ?, "
                + "fecha_vencimiento = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            llenarDatos(sentencia, producto);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo actualizar: el producto ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar: el producto ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    // pone los datos del producto en los ? del INSERT y del UPDATE
    // (el INSERT y el UPDATE tienen las mismas columnas y en el mismo orden)
    private void llenarDatos(PreparedStatement sentencia, Producto producto) throws SQLException {
        // datos comunes
        sentencia.setString(2, producto.getNombre());
        sentencia.setString(3, producto.getMarca());
        sentencia.setInt(4, producto.getCosto());
        sentencia.setInt(5, producto.getStock());
        sentencia.setString(6, producto.getEstado());
        sentencia.setString(7, producto.getProveedor().getRut());
        sentencia.setString(14, producto.getCodigo());

        // primero dejamos vacios (null) los datos de cada tipo
        sentencia.setObject(8, null);
        sentencia.setObject(9, null);
        sentencia.setObject(10, null);
        sentencia.setObject(11, null);
        sentencia.setObject(12, null);
        sentencia.setObject(13, null);

        // despues llenamos solo los del tipo que corresponde
        if (producto instanceof Bebida) {
            Bebida bebida = (Bebida) producto;
            sentencia.setInt(1, 1);
            sentencia.setInt(8, bebida.getVolumen());
            sentencia.setString(9, bebida.getEnvase());
        } else if (producto instanceof Golosina) {
            Golosina golosina = (Golosina) producto;
            sentencia.setInt(1, 2);
            sentencia.setInt(10, golosina.getPeso());
            sentencia.setString(11, golosina.getCategoria());
            sentencia.setDate(13, Date.valueOf(golosina.getFechaVencimiento()));
        } else if (producto instanceof Lacteo) {
            Lacteo lacteo = (Lacteo) producto;
            sentencia.setInt(1, 3);
            sentencia.setString(12, lacteo.getSubtipo());
            sentencia.setDate(13, Date.valueOf(lacteo.getFechaVencimiento()));
        }
    }

    // convierte una fila de la base de datos en un objeto Bebida, Golosina o Lacteo
    private Producto crearProducto(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor(rs.getString("rut_proveedor"),
                rs.getString("nombre_proveedor"), rs.getString("telefono"));

        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca");
        int costo = rs.getInt("costo");
        int stock = rs.getInt("stock");
        String estado = rs.getString("estado");
        int tipo = rs.getInt("id_tipo");

        Producto producto;
        if (tipo == 1) {
            producto = new Bebida(codigo, nombre, marca, costo, stock, estado, proveedor,
                    rs.getInt("volumen_ml"), rs.getString("envase"));
        } else if (tipo == 2) {
            producto = new Golosina(codigo, nombre, marca, costo, stock, estado, proveedor,
                    rs.getInt("peso_gramos"), rs.getString("categoria"),
                    rs.getDate("fecha_vencimiento").toLocalDate());
        } else {
            producto = new Lacteo(codigo, nombre, marca, costo, stock, estado, proveedor,
                    rs.getString("subtipo"), rs.getDate("fecha_vencimiento").toLocalDate());
        }
        return producto;
    }
}
