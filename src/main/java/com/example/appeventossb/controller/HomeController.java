package com.example.appeventossb.controller;

import javafx.fxml.FXML;
import java.util.function.Consumer;

public class HomeController {

    // La accion de navegar que viene desde hellocontroller
    private Consumer<String> navegar;

    // HelloController nos pasa aquí la acción de navegar
    public void setNavegar(Consumer<String> navegar) {
        this.navegar = navegar;
    }

    // Metodo para hacer que cuando se pulse un panel se vayan a las pestañas tambien
    // Cuando se pulsa la tarjeta se dirije a x sitio
    private void ir(String archivo) {
        if (navegar == null) {
            System.out.println("ERROR: HelloController no ha llamado a setNavegar");
            return;
        }
        navegar.accept(archivo);
    }

    @FXML private void irAMusica()     { ir("musica-view.fxml"); }
    @FXML private void irATecnologia() { ir("tecnologia-view.fxml"); }
    @FXML private void irADeporte()    { ir("deporte-view.fxml"); }
    @FXML private void irACultura()    { ir("cultura-view.fxml"); }
    @FXML private void irAEventos()    { ir("eventos-view.fxml"); }
}