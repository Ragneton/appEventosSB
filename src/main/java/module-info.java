module com.example.appeventossb {
    requires javafx.controls;
    requires javafx.fxml;
    requires Componentes.AgueraDaniel;


    opens com.example.appeventossb to javafx.fxml;
    exports com.example.appeventossb;
    exports com.example.appeventossb.controller;
    opens com.example.appeventossb.controller to javafx.fxml;
}