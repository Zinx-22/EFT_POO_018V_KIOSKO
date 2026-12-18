package cl.duoc.kiosko.repository;

import cl.duoc.kiosko.dao.PersistenciaException;
import cl.duoc.kiosko.dao.ProductoDAO;
import cl.duoc.kiosko.dao.ProductoJdbcDAO;
import cl.duoc.kiosko.dao.ProveedorDAO;
import cl.duoc.kiosko.dao.ProveedorJdbcDAO;
import cl.duoc.kiosko.model.Producto;

import java.util.List;

// El controlador solo usa esta clase, y esta clase usa los DAO.
public class KioskoRepository {

    private ProductoDAO productoDAO = new ProductoJdbcDAO();
    private ProveedorDAO proveedorDAO = new ProveedorJdbcDAO();

    public List<Producto> listarProductos() throws PersistenciaException {
        return productoDAO.obtenerTodos();
    }

    public void registrarProducto(Producto producto) throws PersistenciaException {
        if (productoDAO.existeCodigo(producto.getCodigo())) {
            throw new PersistenciaException("Ya existe un producto con el codigo " + producto.getCodigo() + ".");
        }
        guardarProveedorSiEsNuevo(producto);
        productoDAO.insertar(producto);
    }

    public void actualizarProducto(Producto producto) throws PersistenciaException {
        guardarProveedorSiEsNuevo(producto);
        productoDAO.actualizar(producto);
    }

    public void eliminarProducto(String codigo) throws PersistenciaException {
        productoDAO.eliminar(codigo);
    }

    // vende el producto (descuenta stock) y guarda el cambio en la base de datos
    public int cobrar(Producto producto, int cantidad) throws PersistenciaException {
        int total = producto.vender(cantidad);
        productoDAO.actualizar(producto);
        return total;
    }

    // si el proveedor no esta en la base de datos, lo guarda
    private void guardarProveedorSiEsNuevo(Producto producto) throws PersistenciaException {
        String rut = producto.getProveedor().getRut();
        if (!proveedorDAO.existeRut(rut)) {
            proveedorDAO.insertar(producto.getProveedor());
        }
    }
}
