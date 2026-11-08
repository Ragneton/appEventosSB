package com.example.appeventossb;

import javafx.scene.control.Alert;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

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