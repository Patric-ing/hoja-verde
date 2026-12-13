package org.example.hojaverde;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import cl.hojaverde.controller.PrincipalController;
import cl.hojaverde.model.OrderManager;
import cl.hojaverde.repository.Repository;
import cl.hojaverde.model.Client;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1180, 720);
        OrderManager orderManager = new OrderManager();
        Repository repository = new Repository();
        try {
            for (Client client : repository.listarClientes()){
                orderManager.agregarCliente(client);
            }

        }catch (SQLException e){
            throw new IOException("Error al cargar los clientes.", e);
        }
        PrincipalController controller = fxmlLoader.getController();
        controller.setGestorPedidos(orderManager);
        controller.setRepository(repository);
        stage.setTitle("Hoja verde");
        stage.setScene(scene);
        stage.show();
    }
}
