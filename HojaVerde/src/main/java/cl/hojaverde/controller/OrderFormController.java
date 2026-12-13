package cl.hojaverde.controller;

import cl.hojaverde.model.*;
import cl.hojaverde.repository.Repository;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OrderFormController {
    private OrderManager orderManager;
    private Client client;
    private Order pedidoEditar;
    private Repository repository;

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblMensaje;
    @FXML
    private TextField tfIdentificador;
    @FXML
    private TextField tfDireccionEntrega;
    @FXML
    private ComboBox<String> cbTipo;
    @FXML
    private ComboBox<Comuna> cbComuna;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private HBox boxPasto;
    @FXML
    private HBox boxArbol;
    @FXML
    private HBox boxPlanta;
    @FXML
    private TextField tfMetros;
    @FXML
    private TextField tfAltura;
    @FXML
    private TextField tfDiametro;
    @FXML
    private CheckBox chkPreparacion;
    @FXML
    private CheckBox chkPlantacion;
    @FXML
    private CheckBox chkDecorativa;
    @FXML
    private CheckBox chkNuevoCliente;
    @FXML
    private VBox boxNuevoCliente;
    @FXML
    private TextField tfRutCliente;
    @FXML
    private TextField tfNombreCliente;
    @FXML
    private TextField tfDireccionCliente;

    public void setDatos(OrderManager orderManager, Client client){
        this.orderManager = orderManager;
        this.client = client;
    }
    public void setRepository(Repository repository) {
        this.repository = repository;
    }

    @FXML
    public void initialize(){
        cbTipo.getItems().addAll("Árbol", "Pasto", "Planta de interior");
        cbComuna.getItems().addAll(Comuna.values());
    }

    @FXML
    public void onCancelar(ActionEvent actionEvent){
        Stage ventana = (Stage) tfIdentificador.getScene().getWindow();
        ventana.close();

    }
    @FXML
    public void onGuardar(ActionEvent actionEvent) {
        try {
            String identificador = tfIdentificador.getText();
            String tipo = cbTipo.getValue();
            Comuna comuna = cbComuna.getValue();
            String direccion = tfDireccionEntrega.getText();

            if (orderManager == null || repository == null) {
                lblMensaje.setText("No se encontró el gestor o Repository.");
                return;
            }

            if (client == null && !chkNuevoCliente.isSelected()) {
                lblMensaje.setText("Debes seleccionar un cliente.");
                return;
            }

            Order order;

            if ("Árbol".equals(tipo)) {
                order = new OrderTree(identificador, comuna, direccion,
                        dpFecha.getValue(),
                        Double.parseDouble(tfAltura.getText()),
                        chkPlantacion.isSelected());

            } else if ("Planta de interior".equals(tipo)) {
                order = new OrderInsidePlant(identificador, comuna, direccion,
                        dpFecha.getValue(),
                        Double.parseDouble(tfDiametro.getText()),
                        chkDecorativa.isSelected());

            } else if ("Pasto".equals(tipo)) {
                order = new OrderGrass(identificador, comuna, direccion,
                        dpFecha.getValue(),
                        Double.parseDouble(tfMetros.getText()),
                        chkPreparacion.isSelected());

            } else {
                lblMensaje.setText("Debes seleccionar un tipo de pedido.");
                return;
            }

            if (pedidoEditar != null) {
                repository.modificarPedido(order);
                modificarPedido(order);
                onCancelar(actionEvent);
                return;
            }

            if (orderManager.buscarPedidoPorIdentificador(identificador) != null) {
                lblMensaje.setText("Este pedido ya está registrado.");
                return;
            }

            if (chkNuevoCliente.isSelected()) {

                Client nuevoCliente = new Client(
                        tfRutCliente.getText(),
                        tfNombreCliente.getText(),
                        tfDireccionCliente.getText());

                if (orderManager.buscarClientePorRut(nuevoCliente.getRut()) != null) {
                    lblMensaje.setText("Ese RUT ya está registrado.");
                    return;
                }

                repository.agregarCliente(nuevoCliente);
                orderManager.agregarCliente(nuevoCliente);
                client = nuevoCliente;
                chkNuevoCliente.setSelected(false);
                onNuevoCliente(actionEvent);
            }

            if (orderManager.buscarClientePorRut(client.getRut()) == null) {
                lblMensaje.setText("Cliente no encontrado.");
                return;
            }

            repository.agregarPedido(order, client.getRut());

            if (orderManager.agregarPedidoCliente(client.getRut(), order)) {
                onCancelar(actionEvent);
            }

        } catch (NumberFormatException e) {
            lblMensaje.setText("El número ingresado debe ser válido.");

        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());

        } catch (SQLException e) {
            lblMensaje.setText("Error en MySQL: " + e.getMessage());
        }
    }
    @FXML
    public void onTipoSeleccionado(ActionEvent actionEvent){
        String tipo = cbTipo.getValue();

        boxArbol.setVisible(false);
        boxArbol.setManaged(false);

        boxPasto.setVisible(false);
        boxPasto.setManaged(false);

        boxPlanta.setVisible(false);
        boxPlanta.setManaged(false);

        if ("Árbol".equals(tipo)) {
            boxArbol.setVisible(true);
            boxArbol.setManaged(true);
        }else if ("Pasto".equals(tipo)){
            boxPasto.setVisible(true);
            boxPasto.setManaged(true);
        }else if ("Planta de interior".equals(tipo)){
            boxPlanta.setVisible(true);
            boxPlanta.setManaged(true);
        }

    }
    @FXML public void onNuevoCliente(ActionEvent actionEvent) {
        boolean nuevo = chkNuevoCliente.isSelected();

        boxNuevoCliente.setVisible(nuevo);
        boxNuevoCliente.setManaged(nuevo);
    }
    @FXML public void cargarPedido(Order order) {
        this.pedidoEditar = order;

        lblTitulo.setText("Editar pedido.");

        tfIdentificador.setText(order.getIdentificador());
        tfIdentificador.setEditable(false);

        cbComuna.setValue(order.getComuna());
        tfDireccionEntrega.setText(order.getDireccionEntrega());
        dpFecha.setValue(order.getFechaComprometida());

        if (order instanceof OrderTree){
            OrderTree tree = (OrderTree) order;

            cbTipo.setValue("Árbol");
            tfAltura.setText(String.valueOf(tree.getAltura()));
            chkPlantacion.setSelected(tree.isPlantacionIncluida());

        }else if (order instanceof OrderGrass) {
            OrderGrass grass = (OrderGrass) order;

            cbTipo.setValue("Pasto");
            tfMetros.setText(String.valueOf(grass.getMetrosCuadrados()));
            chkPreparacion.setSelected(grass.isPreparacionTerreno());

        }else if (order instanceof OrderInsidePlant){
            OrderInsidePlant plant = (OrderInsidePlant) order;

            cbTipo.setValue("Planta de interior");
            tfDiametro.setText(String.valueOf(plant.getDiametroMaceta()));
            chkDecorativa.setSelected(plant.isMacetaDecorativa());
        }
        onTipoSeleccionado(null);
        cbTipo.setDisable(true);
        chkNuevoCliente.setVisible(false);
        chkNuevoCliente.setDisable(false);
    }
    public void modificarPedido(Order datosNuevos) {
        pedidoEditar.setComuna(datosNuevos.getComuna());
        pedidoEditar.setDireccionEntrega(datosNuevos.getDireccionEntrega());
        pedidoEditar.setFechaComprometida(datosNuevos.getFechaComprometida());

        if (pedidoEditar instanceof OrderTree) {
            OrderTree tree = (OrderTree) pedidoEditar;
            OrderTree nuevo = (OrderTree) datosNuevos;

            tree.setAltura(nuevo.getAltura());
            tree.setPlantacionIncluida(nuevo.isPlantacionIncluida());
        }else if (pedidoEditar instanceof OrderGrass) {
            OrderGrass grass = (OrderGrass) pedidoEditar;
            OrderGrass nuevo = (OrderGrass) datosNuevos;

            grass.setMetrosCuadrados(nuevo.getMetrosCuadrados());
            grass.setPreparacionTerreno(nuevo.isPreparacionTerreno());
        }else if (pedidoEditar instanceof OrderInsidePlant) {
            OrderInsidePlant plant = (OrderInsidePlant) pedidoEditar;
            OrderInsidePlant nuevo = (OrderInsidePlant) datosNuevos;

            plant.setDiametroMaceta(nuevo.getDiametroMaceta());
            plant.setMacetaDecorativa(nuevo.isMacetaDecorativa());
        }
    }

}
