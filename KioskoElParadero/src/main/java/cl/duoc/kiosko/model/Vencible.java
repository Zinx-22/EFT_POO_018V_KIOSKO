package cl.duoc.kiosko.model;

import java.time.LocalDate;

// Interfaz para los productos que tienen fecha de vencimiento (Golosina y Lacteo)
public interface Vencible {

    LocalDate getFechaVencimiento();

    // true si la fecha de vencimiento ya paso
    boolean estaVencido();

    // true si vence en 3 dias o menos
    boolean estaPorVencer();
}
