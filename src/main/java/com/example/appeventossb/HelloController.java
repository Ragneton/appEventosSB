package com.example.appeventossb;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class HelloController {

    @FXML
    private BorderPane root;

    @FXML
    public void initialize() {
        cargarHome();                       // <-- cambia: antes cargarVista("home-view.fxml")
    }

    @FXML private void irAHome() {
        cargarHome();                       // <-- cambia
    }

    @FXML private void irAMusica()     { cargarVista("musica-view.fxml"); }
    @FXML private void irATecnologia() { cargarVista("tecnologia-view.fxml"); }
    @FXML private void irADeporte()    { cargarVista("deporte-view.fxml"); }
    @FXML private void irACultura()    { cargarVista("cultura-view.fxml"); }

    // Carga Home y le pasa la acción de navegar a su controlador   <-- método nuevo
    private void cargarHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("home-view.fxml"));
            root.setCenter(loader.load());

            HomeController homeController = loader.getController();
            homeController.setNavegar(this::cargarVista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Carga cualquier otra vista y la pone en el centro
    private void cargarVista(String archivo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(archivo));
            root.setCenter(loader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}