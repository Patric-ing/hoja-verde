package cl.hojaverde.modelo;

import java.util.ArrayList;
import java.util.List;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String direccion;
    private List<Pedido> pedidos;

    public Cliente(String rut, String nombreCompleto, String direccion) {

        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacio.");
        }

        if (nombreCompleto == null || nombreCompleto.isBlank()){
            throw new IllegalArgumentException("El Nombre no puede estar vacio.");
        }

        if (direccion == null || direccion.isBlank()){
            throw new IllegalArgumentException("La Direccion no puede estar vacia.");
        }
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.pedidos = new ArrayList<>();
    }
    public void agregarPedido(Pedido pedido) {
        if (pedido == null){
            throw new IllegalArgumentException("El pedido no puede ser nulo.")
        }
        pedidos.add(pedido);
    }
    public void eliminarPedido(Pedido pedido) {
        pedidos.remove(pedido);
    }
    public int getCantidadPedidos(){
        return pedidos.size();
    }
    public double calcularTotalPedidos(){
        double total = 0;
        boolean aplicaDescuento = pedidos.size() >=3;
        for (Pedido pedido : pedidos){
            double precio = pedido.calcularPrecio();
            if (aplicaDescuento){
                precio = precio * 0.90;
            }
            total = total + precio;
        }
        return total;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getDireccion() {
        return direccion;
    }

    public List<Pedido> getPedidos() {
        return new ArrayList<>(pedidos);
    }
}
