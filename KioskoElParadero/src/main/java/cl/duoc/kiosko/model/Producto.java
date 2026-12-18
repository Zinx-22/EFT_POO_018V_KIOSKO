package cl.duoc.kiosko.model;

// Clase padre de todos los productos. Es abstracta porque no se crea un producto generico,
// siempre es una Bebida, una Golosina o un Lacteo.
public abstract class Producto {

    // estados posibles de un producto
    public static final String PEDIDO = "Pedido";
    public static final String RECIBIDO = "Recibido";
    public static final String EN_VENTA = "En venta";
    public static final String AGOTADO = "Agotado";
    public static final String[] ESTADOS = {PEDIDO, RECIBIDO, EN_VENTA, AGOTADO};

    private String codigo;
    private String nombre;
    private String marca;
    private int costo;
    private int stock;
    private String estado;
    private Proveedor proveedor;

    public Producto(String codigo, String nombre, String marca, int costo, int stock,
                    String estado, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setCosto(costo);
        setStock(stock);
        setEstado(estado);
        setProveedor(proveedor);
    }

    // cada clase hija escribe estos metodos a su manera
    public abstract String getTipo();

    public abstract String getPrefijo();

    public abstract int calcularPrecioVenta();

    // redondea a la decena, ej: 1234 queda en 1230 y 1235 queda en 1240
    public int redondear(double precio) {
        return (int) Math.round(precio / 10) * 10;
    }

    // vende una cantidad y devuelve el total a cobrar
    public int vender(int cantidad) {
        if (!estado.equals(EN_VENTA)) {
            throw new IllegalArgumentException("Solo se pueden vender productos en estado En venta.");
        }
        if (this instanceof Vencible) {
            Vencible vencible = (Vencible) this;
            if (vencible.estaVencido()) {
                throw new IllegalArgumentException("El producto " + codigo + " esta vencido, no se puede vender.");
            }
        }
        if (cantidad < 1 || cantidad > 50) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 50.");
        }
        if (cantidad > stock) {
            throw new IllegalArgumentException("Stock insuficiente: quedan " + stock + " unidades.");
        }
        int total = calcularPrecioVenta() * cantidad;
        stock = stock - cantidad;
        if (stock == 0) {
            estado = AGOTADO;
        }
        return total;
    }

    //revisa que el estado cuadre con el stock antes de guardar
    public void revisarEstado() {
        if (estado.equals(AGOTADO) && stock > 0) {
            estado = EN_VENTA;
        } else if (estado.equals(EN_VENTA) && stock == 0) {
            estado = AGOTADO;
        } else if (estado.equals(RECIBIDO) && stock == 0) {
            throw new IllegalArgumentException("Un producto Recibido debe tener stock mayor que 0.");
        } else if (estado.equals(PEDIDO) && stock > 0) {
            throw new IllegalArgumentException("Si el producto tiene stock, su estado debe ser Recibido.");
        }
    }

    // metodos que usa la tabla para mostrar el proveedor y el precio
    public String getNombreProveedor() {
        return proveedor.getNombre();
    }

    public String getPrecioTexto() {
        return "$" + calcularPrecioVenta();
    }

    // ---------- getters y setters ----------

    public String getCodigo() {
        return codigo;
    }

    // es private: el codigo no se puede cambiar despues de crear el producto
    private void setCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("Ingresa el codigo.");
        }
        codigo = codigo.trim().toUpperCase();
        // formato: prefijo del tipo + guion + 4 numeros, ej: BEB-0001
        boolean valido = codigo.length() == 8 && codigo.startsWith(getPrefijo() + "-");
        for (int i = 4; i < codigo.length() && valido; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                valido = false;
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("El codigo debe ser " + getPrefijo() + "-0001 (prefijo, guion y 4 numeros).");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el nombre del producto.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa la marca.");
        }
        this.marca = marca.trim();
    }

    public int getCosto() {
        return costo;
    }

    public void setCosto(int costo) {
        if (costo < 100 || costo > 20000) {
            throw new IllegalArgumentException("El costo debe estar entre 100 y 20000.");
        }
        this.costo = costo;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > 500) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y 500.");
        }
        this.stock = stock;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        boolean existe = false;
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                existe = true;
            }
        }
        if (!existe) {
            throw new IllegalArgumentException("Selecciona el estado del producto.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Ingresa los datos del proveedor.");
        }
        this.proveedor = proveedor;
    }
}
