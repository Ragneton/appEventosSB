package com.example.appeventossb;

import javafx.scene.control.*;
import javafx.util.converter.IntegerStringConverter;

import java.time.LocalDate;

// Métodos sueltos que se usan en varios controladores
public class Utilidades {

    // Muestra una ventana de aviso
    public static void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Rellena un desplegable y hace que, mientras no haya nada elegido, muestre "Elige una opción"
    // (también después de limpiar con setValue(null))
    public static void prepararCombo(ComboBox<String> combo, String... opciones) {
        combo.getItems().addAll(opciones);
        combo.setPromptText("Elige una opción");
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean vacio) {
                super.updateItem(item, vacio);
                setText(vacio || item == null ? "Elige una opción" : item);
            }
        });
    }

    // La fecha solo se puede elegir en el calendario (no se escribe) y no se pueden elegir días pasados
    public static void prepararFecha(DatePicker selector) {
        selector.setEditable(false);
        selector.setDayCellFactory(calendario -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacio) {
                super.updateItem(fecha, vacio);
                setDisable(!vacio && fecha.isBefore(LocalDate.now()));
            }
        });
    }

    // Aforo: se puede escribir (solo números, hasta el máximo) y las flechas suben de 1 en 1
    public static void prepararAforo(Spinner<Integer> spinner, int maximo) {
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, maximo, 500, 1));
        spinner.setEditable(true);

        // Si el campo se deja vacío, cuenta como 0 (y luego la validación avisa)
        IntegerStringConverter convertidor = new IntegerStringConverter() {
            @Override
            public Integer fromString(String texto) {
                return texto == null || texto.isEmpty() ? 0 : super.fromString(texto);
            }
        };

        // El filtro solo deja escribir números que no superen el máximo
        TextFormatter<Integer> formato = new TextFormatter<>(convertidor, 500, cambio -> {
            String nuevo = cambio.getControlNewText();
            if (nuevo.isEmpty()) {
                return cambio;
            }
            if (nuevo.matches("\\d{1,6}") && Integer.parseInt(nuevo) <= maximo) {
                return cambio;
            }
            return null;   // cambio rechazado
        });

        // El texto del campo y el valor del Spinner van siempre a la par
        spinner.getEditor().setTextFormatter(formato);
        spinner.getValueFactory().valueProperty().bindBidirectional(formato.valueProperty());
    }

    // Cada vez que se mueve el slider, actualiza el número de al lado
    public static void enlazar(Slider slider, Label etiqueta) {
        slider.valueProperty().addListener((obs, viejo, nuevo) ->
                etiqueta.setText(String.valueOf(nuevo.intValue())));
    }

}