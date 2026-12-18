package cl.duoc.kiosko.model;

// Proveedor del kiosko. Un proveedor puede entregar varios productos.
public class Proveedor {

    private String rut;
    private String nombre;
    private String telefono;

    public Proveedor(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    // el rut se escribe sin puntos y con guion, ej: 12345678-9
    public void setRut(String rut) {
        if (rut == null || rut.trim().length() < 9 || rut.trim().length() > 10 || !rut.contains("-")) {
            throw new IllegalArgumentException("El RUT debe ser como 12345678-9 (sin puntos y con guion).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el nombre del proveedor.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    // el telefono debe tener 9 numeros
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().length() != 9) {
            throw new IllegalArgumentException("El telefono debe tener 9 numeros, ej: 912345678.");
        }
        for (int i = 0; i < telefono.trim().length(); i++) {
            if (!Character.isDigit(telefono.trim().charAt(i))) {
                throw new IllegalArgumentException("El telefono solo puede tener numeros.");
            }
        }
        this.telefono = telefono.trim();
    }
}
