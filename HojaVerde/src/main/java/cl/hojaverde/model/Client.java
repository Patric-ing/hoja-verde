package cl.hojaverde.model;

import java.util.ArrayList;
import java.util.List;

public class Client {

    private String rut;
    private String nombreCompleto;
    private String direccion;
    private List<Order> orders;

    public Client(String rut, String nombreCompleto, String direccion) {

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
        this.orders = new ArrayList<>();
    }
    public void agregarPedido(Order order) {
        if (order == null){
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        orders.add(order);
    }
    public void eliminarPedido(Order order) {

        orders.remove(order);
    }
    public int getCantidadPedidos(){

        return orders.size();
    }
    public double calcularTotalPedidos(){
        double total = 0;
        boolean aplicaDescuento = orders.size() >=3;
        for (Order order : orders){
            double precio = order.calcularPrecio();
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

    public List<Order> getPedidos() {
        return new ArrayList<>(orders);
    }
}
