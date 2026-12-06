module org.example.hojaverde {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.hojaverde to javafx.fxml;
    exports org.example.hojaverde;
}