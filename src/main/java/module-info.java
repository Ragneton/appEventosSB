module com.example.appeventossb {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.appeventossb to javafx.fxml;
    exports com.example.appeventossb;
}