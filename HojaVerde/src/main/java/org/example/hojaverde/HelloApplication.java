package org.example.hojaverde;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import cl.hojaverde.controller.PrincipalController;
import cl.hojaverde.model.OrderManager;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1180, 720);
        OrderManager orderManager = new OrderManager();
        PrincipalController controller = fxmlLoader.getController();
        controller.setGestorPedidos(orderManager);
        stage.setTitle("Hoja verde");
        stage.setScene(scene);
        stage.show();
    }
}
