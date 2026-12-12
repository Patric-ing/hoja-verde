module org.example.hojaverde {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.hojaverde to javafx.fxml;
    exports org.example.hojaverde;
    opens cl.hojaverde.controller to javafx.fxml;
}