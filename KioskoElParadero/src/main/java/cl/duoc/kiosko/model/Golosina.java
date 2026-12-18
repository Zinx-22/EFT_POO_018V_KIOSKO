package cl.duoc.kiosko.model;

import java.time.LocalDate;

// Golosina: precio = costo + 50%, pero si es chocolate es costo + 60%
public class Golosina extends Producto implements Vencible {

    public static final String[] CATEGORIAS = {"Dulce", "Salado", "Chocolate"};

    private int peso;
    private String categoria;
    private LocalDate fechaVencimiento;

    public Golosina(String codigo, String nombre, String marca, int costo, int stock,
                    String estado, Proveedor proveedor, int peso, String categoria,
                    LocalDate fechaVencimiento) {
        super(codigo, nombre, marca, costo, stock, estado, proveedor);
        setPeso(peso);
        setCategoria(categoria);
        setFechaVencimiento(fechaVencimiento);
    }

    @Override
    public String getTipo() {
        return "Golosina";
    }

    @Override
    public String getPrefijo() {
        return "GOL";
    }

    @Override
    public int calcularPrecioVenta() {
        double precio;
        if (categoria.equals("Chocolate")) {
            precio = getCosto() * 1.60;
        } else {
            precio = getCosto() * 1.50;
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

    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        if (peso < 10 || peso > 1000) {
            throw new IllegalArgumentException("El peso debe estar entre 10 y 1000 gramos.");
        }
        this.peso = peso;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Selecciona la categoria.");
        }
        this.categoria = categoria;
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
