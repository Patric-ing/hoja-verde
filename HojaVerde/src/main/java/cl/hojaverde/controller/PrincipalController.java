package cl.hojaverde.controller;

import cl.hojaverde.model.*;
import cl.hojaverde.repository.Repository;
import cl.hojaverde.model.OrderState;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import java.io.IOException;
import java.sql.SQLException;

public class PrincipalController {
    private OrderManager orderManager;
    private Repository repository;
    @FXML
    private Label lblCantidadPedidos;
    @FXML
    private Label lblTotalGeneral;
    @FXML
    private TextField tfRut;
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfDireccion;
    @FXML
    private TableView<Client> tablaClients;
    @FXML
    private TableColumn<Client, String> colRut;
    @FXML
    private TableColumn<Client, String> colNombre;
    @FXML
    private TableColumn<Client,String> colDirection;
    @FXML
    private TableColumn<Client, Integer> colCandida;
    @FXML
    private TableColumn<Client, Double> colTotalCliente;
    @FXML
    private TableView<Order> tblPedidos;
    @FXML
    private TableColumn<Order, String> colIdentificador;
    @FXML
    private TableColumn<Order, String> colTipo;
    @FXML
    private TableColumn<Order, String> colCliente;
    @FXML
    private TableColumn<Order, String> colEstado;
    @FXML
    private TableColumn<Order, Double> colPrecio;
    @FXML
    private TextField txtBuscar;
    @FXML
    public void initialize() {
        colRut.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));

        colNombre.setCellValueFactory(dato ->  new SimpleStringProperty(dato.getValue().getNombreCompleto()));

        colDirection.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getDireccion()));

        colCandida.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getCantidadPedidos()));

        colTotalCliente.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().calcularTotalPedidos()));

        colIdentificador.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getIdentificador()));

        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado().name()));

        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(obtenerTipoPedido(dato.getValue())));

        colCliente.setCellValueFactory(dato ->{
            Client client = obtenerClientePedido(dato.getValue());

            if (client != null) {
                return new SimpleStringProperty(client.getNombreCompleto());
            }
            return new SimpleStringProperty("");
        });
        colPrecio.setCellValueFactory(dato -> new SimpleObjectProperty<>(obtenerPrecioPedido(dato.getValue())));

        txtBuscar.textProperty().addListener((observable, anteriorn, nuevo)-> filtrarPedidos());

    }

    private Client obtenerClientePedido(Order order) {
        for (Client client : orderManager.getClientes()) {
            if(client.getPedidos().contains(order)){
                return client;
            }
        }
        return null;
    }

    private double obtenerPrecioPedido(Order order) {
        Client client = obtenerClientePedido(order);
        double precio = order.calcularPrecio();

        if (client != null && client.getCantidadPedidos() >= 3) {
            precio = precio * 0.90;
        }
        return precio;
    }

    private String obtenerTipoPedido(Order order) {
        if (order instanceof OrderTree) {
            return "Árbol";
        }else if (order instanceof  OrderGrass){
            return "Pasto";
        }else if (order instanceof OrderInsidePlant){
            return "Planta de interior";
        }
        return "";

    }

    private void actualizarTablas() {
        tablaClients.getItems().clear();

        for (Client client : orderManager.getClientes()) {
            tablaClients.getItems().add(client);

        }
        filtrarPedidos();
    }

    private void filtrarPedidos(){
        if(orderManager == null){
            return;
        }

        String busqueda = txtBuscar.getText().trim().toLowerCase();

        tblPedidos.getItems().clear();

        for (Client client : orderManager.getClientes()) {
            for (Order order : client.getPedidos()) {

                if (order.getIdentificador().toLowerCase().contains(busqueda) || client.getNombreCompleto().toLowerCase().contains(busqueda) || client.getRut().contains(busqueda)){

                    tblPedidos.getItems().add(order);
                }
            }
        }
    }

    public void setGestorPedidos(OrderManager orderManager) {
        this.orderManager = orderManager;
        actualizarTablas();
        actualizarIndicadores();
    }
    public void setRepository(Repository repository){
        this.repository = repository;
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
        Order order = orderManager.buscarPedidoPorIdentificador(identificador);

        if (order == null || order.getEstado() == OrderState.INSTALADO) {
            mostrarError("El pedido no existe o ya esta instalado.");
            return false;
        }
        OrderState siguiente = switch (order.getEstado()) {
            case SOLICITADO -> OrderState.PREPARADO;
            case PREPARADO -> OrderState.DESPACHADO;
            case DESPACHADO -> OrderState.INSTALADO;
            case INSTALADO -> OrderState.INSTALADO;
        };
        try {
            repository.actualizarEstadoPedido(identificador, siguiente);
            orderManager.avanzarEstadoPedido(identificador);
            actualizarIndicadores();
            return true;
        }catch (SQLException e) {
            mostrarError("Error al cambiar el estado: " + e.getMessage());
            return false;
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

    private boolean confirmarEliminacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Hoja verde");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }


    public void onAgregarPedido(ActionEvent actionEvent) {
        Client client = tablaClients.getSelectionModel().getSelectedItem();



        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/hojaverde/ventana-secundaria.fxml"));

            Scene scene = new Scene(loader.load());

            OrderFormController controller = loader.getController();
            controller.setDatos(orderManager,  client);
            controller.setRepository(repository);

            Stage ventana = new Stage();
            ventana.setTitle("Nuevo pedido.");
            ventana.setScene(scene);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            actualizarTablas();
            actualizarIndicadores();
        }catch(IOException e){
            mostrarError("No se pudo abrir el formulario.");
        }
    }

    public void onAvanzarEstado(ActionEvent actionEvent) {
        Order order = tblPedidos.getSelectionModel().getSelectedItem();

        if(order != null) {
            avanzarEstadoPedido(order.getIdentificador());
            actualizarTablas();
        }else {
            mostrarError("Debes seleccionar un pedido.");
        }
    }

    public void onEliminarPedido(ActionEvent actionEvent) {
        Order order = tblPedidos.getSelectionModel().getSelectedItem();

        if(order != null){
            Client client = obtenerClientePedido(order);

            if (client != null && confirmarEliminacion("¿Deseas eliminar este pedido?")){
                try{
                    repository.eliminarPedido(order.getIdentificador());
                    eliminarPedido(client.getRut(), order.getIdentificador());
                    actualizarTablas();
                    actualizarIndicadores();
                }catch (SQLException e) {
                    mostrarError("Error al eliminar el pedido: " + e.getMessage());
                }
            }
        }else {
            mostrarError("Debes seleccionar un pedido.");
        }

    }

    public void onAgregarCliente(ActionEvent actionEvent) {
        try {
            Client client = new Client(tfRut.getText(), tfNombre.getText(), tfDireccion.getText());

            if (orderManager.buscarClientePorRut(client.getRut()) != null) {
                mostrarError("Ese RUT ya esta registrado.");
                return;
            }
            repository.agregarCliente(client);

            orderManager.agregarCliente(client.getRut(), client.getNombreCompleto(), client.getDireccion());

            actualizarTablas();
            actualizarIndicadores();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al guardar al cliente" + e.getMessage());
        }
    }
    public void onEliminarCliente(ActionEvent actionEvent) {
        Client client  = tablaClients.getSelectionModel().getSelectedItem();

        if(client != null) {
            if (confirmarEliminacion("¿Deseas eliminar este cliente y sus pedidos?")){
                try {
                    repository.eliminarCliente(client.getRut());
                    eliminarCliente(client.getRut());
                    actualizarTablas();
                    actualizarIndicadores();
                }catch (SQLException e){
                    mostrarError("Error al eliminar al cliente: " + e.getMessage());
                }
            }
        }else {
            mostrarError("Debes seleccionar un cliente.");
        }
    }

    public void onTipoSeleccionado(ActionEvent actionEvent) {
    }

    public void onCancelar(ActionEvent actionEvent) {
    }

    public void onGuardar(ActionEvent actionEvent) {
    }

    @FXML
    public void onEditarPedido(ActionEvent actionEvent) {
        Order order = tblPedidos.getSelectionModel().getSelectedItem();

        if (order == null) {
            mostrarError("Debes seleccionar un pedido.");
            return;
        }
        Client client = obtenerClientePedido(order);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/hojaverde/ventana-secundaria.fxml"));

            Scene scene = new Scene(loader.load());
            OrderFormController controller = loader.getController();

            controller.setDatos(orderManager, client);
            controller.setRepository(repository);
            controller.cargarPedido(order);

            Stage ventana = new Stage();
            ventana.setTitle("Editar pedido");
            ventana.setScene(scene);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            actualizarTablas();
            actualizarIndicadores();
        }catch (IOException e){
            mostrarError("No se pudo abrir la ventana de edición.");
        }
    }
}

