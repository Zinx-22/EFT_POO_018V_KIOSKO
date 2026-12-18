package cl.duoc.kiosko.model;

// Bebida: precio = costo + 40%, y si es de 1500 ml o mas se suman $200
public class Bebida extends Producto {

    public static final String[] ENVASES = {"Lata", "Plastico", "Vidrio retornable"};

    private int volumen;
    private String envase;

    public Bebida(String codigo, String nombre, String marca, int costo, int stock,
                  String estado, Proveedor proveedor, int volumen, String envase) {
        super(codigo, nombre, marca, costo, stock, estado, proveedor);
        setVolumen(volumen);
        setEnvase(envase);
    }

    @Override
    public String getTipo() {
        return "Bebida";
    }

    @Override
    public String getPrefijo() {
        return "BEB";
    }

    @Override
    public int calcularPrecioVenta() {
        double precio = getCosto() * 1.40;
        if (volumen >= 1500) {
            precio = precio + 200;
        }
        return redondear(precio);
    }

    public int getVolumen() {
        return volumen;
    }

    public void setVolumen(int volumen) {
        if (volumen < 200 || volumen > 3000) {
            throw new IllegalArgumentException("El volumen debe estar entre 200 y 3000 ml.");
        }
        this.volumen = volumen;
    }

    public String getEnvase() {
        return envase;
    }

    public void setEnvase(String envase) {
        if (envase == null) {
            throw new IllegalArgumentException("Selecciona el envase.");
        }
        this.envase = envase;
    }
}
