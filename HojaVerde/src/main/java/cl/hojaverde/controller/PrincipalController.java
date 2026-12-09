package cl.hojaverde.controller;

import cl.hojaverde.model.OrderManager;

public class PrincipalController {
    private OrderManager orderManager;

    public void setGestorPedidos(OrderManager orderManager) {
        this.orderManager = orderManager;
    }
    public int obtenerCantidadPedidos(){
        return orderManager.getCantidadPedidosGeneral();
    }
    public double obtenerTotalGeneral(){
        return orderManager.calcularTotalGeneral();
    }
}
