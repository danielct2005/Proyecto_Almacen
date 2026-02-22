package com.ceballos.proyectoalmacen;

public class Producto {
    private String nombre;
    private int precio;
    private int cantidad; // Nueva variable para saber cuántos llevamos

    // Cuando escaneamos un producto por primera vez, siempre es 1
    public Producto(String nombre, int precio) {
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = 1;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    // Método para poder sumarle más cantidad si pasamos el código de nuevo
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    // ¡La magia de JavaFX! Cuando la columna pregunte por "subtotal", ejecutará esto
    public int getSubtotal() {
        return this.precio * this.cantidad;
    }
}