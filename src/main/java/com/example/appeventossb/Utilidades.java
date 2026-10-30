package com.example.appeventossb;

import javafx.scene.control.Alert;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;

public class Utilidades {
    // Crea un label en negrita para los campos del formulario
    public static Label crearEtiqueta(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle("-fx-font-weight: bold;");
        return etiqueta;
    }

    // Añade una fila de valoración (texto + slider + número) y devuelve el slider
    public static Slider agregarValoracion(GridPane grid, String texto, int fila) {
        Slider slider = new Slider(1, 10, 5);
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setPrefWidth(350);

        Label lblValor = new Label("5");
        lblValor.setStyle("-fx-font-weight: bold; -fx-border-color: #cccccc; -fx-padding: 3 10 3 10;");

        // Cada vez que se mueve el slider, se actualiza el número
        slider.valueProperty().addListener((obs, viejo, nuevo) -> lblValor.setText(String.valueOf(nuevo.intValue())));

        grid.add(new Label(texto), 0, fila);
        grid.add(slider, 1, fila);
        grid.add(lblValor, 2, fila);
        return slider;
    }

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

    // Añade una línea al final del archivo. Si el archivo es nuevo, escribe antes la cabecera
    public static void guardarEnCsv(String archivo, String cabecera, String linea) throws IOException {
        File fichero = new File(archivo);
        boolean esNuevo = !fichero.exists();

        try (PrintWriter pw = new PrintWriter(new FileWriter(fichero, StandardCharsets.UTF_8, true))) {
            if (esNuevo) {
                pw.println(cabecera);
            }
            pw.println(linea);
        }
    }
}