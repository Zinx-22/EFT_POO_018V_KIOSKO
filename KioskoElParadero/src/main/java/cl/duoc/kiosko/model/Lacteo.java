package cl.duoc.kiosko.model;

import java.time.LocalDate;

// Lacteo: precio = costo + 30%, y si vence en 3 dias o menos queda a mitad de precio
public class Lacteo extends Producto implements Vencible {

    public static final String[] SUBTIPOS = {"Leche", "Yogur", "Queso"};

    private String subtipo;
    private LocalDate fechaVencimiento;

    public Lacteo(String codigo, String nombre, String marca, int costo, int stock,
                  String estado, Proveedor proveedor, String subtipo, LocalDate fechaVencimiento) {
        super(codigo, nombre, marca, costo, stock, estado, proveedor);
        setSubtipo(subtipo);
        setFechaVencimiento(fechaVencimiento);
    }

    @Override
    public String getTipo() {
        return "Lacteo";
    }

    @Override
    public String getPrefijo() {
        return "LAC";
    }

    @Override
    public int calcularPrecioVenta() {
        double precio = getCosto() * 1.30;
        if (estaPorVencer()) {
            precio = precio / 2;
        }
        return redondear(precio);
    }

    @Override
    public boolean estaVencido() {
        return fechaVencimiento.isBefore(LocalDate.now());
    }

    @Override
    public boolean estaPorVencer() {
        LocalDate limite = LocalDate.now().plusDays(3);
        return !estaVencido() && !fechaVencimiento.isAfter(limite);
    }

    public String getSubtipo() {
        return subtipo;
    }

    public void setSubtipo(String subtipo) {
        if (subtipo == null) {
            throw new IllegalArgumentException("Selecciona el subtipo.");
        }
        this.subtipo = subtipo;
    }

    @Override
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("Selecciona la fecha de vencimiento.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }
}
