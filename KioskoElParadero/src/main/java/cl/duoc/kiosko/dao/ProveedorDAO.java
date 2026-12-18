package cl.duoc.kiosko.dao;

import cl.duoc.kiosko.model.Proveedor;

// Interfaz DAO de los proveedores
public interface ProveedorDAO {

    boolean existeRut(String rut) throws PersistenciaException;

    void insertar(Proveedor proveedor) throws PersistenciaException;
}
