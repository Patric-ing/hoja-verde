package cl.hojaverde.controller;

import cl.hojaverde.model.OrderManager;
import cl.hojaverde.model.Order;
import cl.hojaverde.model.Client;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PrincipalController {
    private OrderManager orderManager;
    @FXML
    private  Label lblCantidadPedidos;
    @FXML
    private Label lblTotalGeneral;

    public void setGestorPedidos(OrderManager orderManager) {
        this.orderManager = orderManager;
        actualizarIndicadores();
    }
    public int obtenerCantidadPedidos(){
        return orderManager.getCantidadPedidosGeneral();
    }
    public double obtenerTotalGeneral(){
        return orderManager.calcularTotalGeneral();
    }
    public void actualizarIndicadores() {

        if(orderManager == null || lblCantidadPedidos == null || lblTotalGeneral == null){
            return;
        }
        lblCantidadPedidos.setText(String.valueOf(obtenerCantidadPedidos()));

        lblTotalGeneral.setText(String.format("$%.0f", obtenerTotalGeneral()));
    }
    public boolean registrarPedido(String rut, Order order){
        boolean registrado = orderManager.agregarPedidoCliente(rut, order);

        if(registrado){
            actualizarIndicadores();
        }
        return registrado;
    }
    public boolean eliminarPedido(String rut, String identificador) {
        boolean eliminado = orderManager.eliminarPedidoCliente(rut, identificador);

        if (eliminado){
            actualizarIndicadores();
        }
        return eliminado;
    }
    public Order buscarPedido(String identificador){
        return orderManager.buscarPedidoPorIdentificador(identificador);
    }
    public boolean avanzarEstadoPedido(String identificador){
        boolean actualizado = orderManager.avanzarEstadoPedido(identificador);

        if(actualizado){
            actualizarIndicadores();
        }
        return actualizado;
    }
    public void registrarCliente(Client client){
        orderManager.agregarCliente(client);
        actualizarIndicadores();
    }
    public void eliminarCliente(String rut) {
        orderManager.eliminarCliente(rut);
        actualizarIndicadores();
    }


}
