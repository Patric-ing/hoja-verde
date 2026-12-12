package cl.hojaverde.controller;

import cl.hojaverde.model.OrderManager;
import cl.hojaverde.model.Order;
import cl.hojaverde.model.Client;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;

public class PrincipalController {
    private OrderManager orderManager;
    @FXML
    private Label lblCantidadPedidos;
    @FXML
    private Label lblTotalGeneral;

    public void setGestorPedidos(OrderManager orderManager) {
        this.orderManager = orderManager;
        actualizarIndicadores();
    }

    public int obtenerCantidadPedidos() {
        return orderManager.getCantidadPedidosGeneral();
    }

    public double obtenerTotalGeneral() {
        return orderManager.calcularTotalGeneral();
    }

    public void actualizarIndicadores() {

        if (orderManager == null || lblCantidadPedidos == null || lblTotalGeneral == null) {
            return;
        }
        lblCantidadPedidos.setText(String.valueOf(obtenerCantidadPedidos()));

        lblTotalGeneral.setText(String.format("$%.0f", obtenerTotalGeneral()));
    }

    public boolean registrarPedido(String rut, Order order) {

        try {
            boolean registrado = orderManager.agregarPedidoCliente(rut, order);

            if (registrado) {
                actualizarIndicadores();
            } else {
                mostrarError("No se encontro al cliente.");
            }
            return registrado;
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean eliminarPedido(String rut, String identificador) {
        boolean eliminado = orderManager.eliminarPedidoCliente(rut, identificador);

        if (eliminado) {
            actualizarIndicadores();
        } else {
            mostrarError("No se encontro el pedido del cliente.");
        }
        return eliminado;
    }

    public Order buscarPedido(String identificador) {
        return orderManager.buscarPedidoPorIdentificador(identificador);
    }

    public boolean avanzarEstadoPedido(String identificador) {
        boolean actualizado = orderManager.avanzarEstadoPedido(identificador);

        if (actualizado) {
            actualizarIndicadores();
        } else {
            mostrarError("El pedido no existe o ya esta instalado.");
        }
        return actualizado;
    }

    public void registrarCliente(Client client) {
        try {
            orderManager.agregarCliente(client);
            actualizarIndicadores();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    public void eliminarCliente(String rut) {
        if (orderManager.buscarClientePorRut(rut) != null) {
            orderManager.eliminarCliente(rut);
            actualizarIndicadores();
        } else {
            mostrarError("No se encontro al cliente.");
        }

    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Hoja verde");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

        public void onAgregarPedido(ActionEvent actionEvent) {
    }

    public void onAvanzarEstado(ActionEvent actionEvent) {
    }

    public void onEliminarPedido(ActionEvent actionEvent) {
    }

    public void onAgregarCliente(ActionEvent actionEvent) {
    }

    public void onEliminarCliente(ActionEvent actionEvent) {
    }

    public void onTipoSeleccionado(ActionEvent actionEvent) {
    }

    public void onCancelar(ActionEvent actionEvent) {
    }

    public void onGuardar(ActionEvent actionEvent) {
    }
}

