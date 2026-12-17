package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import javafx.scene.layout.Region;
import javafx.scene.control.ScrollPane;

public class HelloController {
    // Carpeta donde están todos los FXML (empieza por / = desde la raíz de resources)
    private static final String RUTA = "/com/example/appeventossb/";

    @FXML
    private BorderPane root;

    @FXML
    public void initialize() {
        cargarHome();
    }
    @FXML private void irAHome(){
        cargarHome();
    }
    @FXML private void irAMusica()     {
        cargarVista("musica-view.fxml");
    }
    @FXML private void irATecnologia() {
        cargarVista("tecnologia-view.fxml");
    }
    @FXML private void irADeporte()    {
        cargarVista("deporte-view.fxml");
    }
    @FXML private void irACultura()    {
        cargarVista("cultura-view.fxml");
    }
    @FXML private void irAEventos() {
        cargarVista("eventos-view.fxml");
    }

    // Carga Home y le pasa la acción de navegar a su controlador
    private void cargarHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + "home-view.fxml"));
            root.setCenter(loader.load());

            HomeController homeController = loader.getController();
            homeController.setNavegar(this::cargarVista);
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cargar la vista: " + e.getMessage());
        }
    }

    // Carga cualquier vista y permite desplazarse si no cabe en pantalla
    private void cargarVista(String archivo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA + archivo));

            // Cargamos el contenido de la vista
            Region contenido = loader.load();

            // Evitamos que el contenido se comprima verticalmente
            contenido.setMinHeight(Region.USE_PREF_SIZE);

            // Lo introducimos en un ScrollPane
            ScrollPane scrollPane = new ScrollPane(contenido);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(false);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

            root.setCenter(scrollPane);

        } catch (IOException e) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo cargar la vista: " + e.getMessage()
            );
        }
    }

}