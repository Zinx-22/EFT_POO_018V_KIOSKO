package cl.duoc.kiosko.dao;

import cl.duoc.kiosko.model.Producto;

import java.util.List;

// Interfaz DAO: dice que operaciones se pueden hacer con los productos
public interface ProductoDAO {

    List<Producto> obtenerTodos() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(Producto producto) throws PersistenciaException;

    void actualizar(Producto producto) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
