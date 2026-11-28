package com.example.appeventossb;

import javafx.scene.control.Alert;

public class Utilidades {
    // Muestra una ventana de aviso
    public static void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Quita lo que rompería el CSV: los ; y los saltos de línea
    public static String limpiar(String texto) {
        return texto.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }
}