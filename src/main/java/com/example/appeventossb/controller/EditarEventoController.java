package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import com.example.appeventossb.model.Evento;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EditarEventoController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtUbicacion;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private CheckBox cbDestacado;

    private final EventoCSVDAO dao = new EventoCSVDAO();

    private Evento evento;
    private Runnable alGuardar;

    @FXML
    public void initialize() {
        Utilidades.prepararFecha(dpFecha);
        Utilidades.prepararAforo(spAforo, 100000);
    }

    // Recibe el evento seleccionado en el listado
    public void setEvento(Evento evento, Runnable alGuardar) {
        this.evento = evento;
        this.alGuardar = alGuardar;

        txtNombre.setText(evento.getNombre());
        txtUbicacion.setText(evento.getUbicacion());

        try {
            dpFecha.setValue(LocalDate.parse(evento.getFecha()));
        } catch (DateTimeParseException e) {
            dpFecha.setValue(null);
        }

        try {
            int aforo = Integer.parseInt(evento.getAforo());
            spAforo.getValueFactory().setValue(aforo);
        } catch (NumberFormatException e) {
            spAforo.getValueFactory().setValue(0);
        }

        cbDestacado.setDisable(evento.getDestacado().equals("-"));
        cbDestacado.setSelected(evento.getDestacado().equals("Sí"));
    }

    @FXML
    private void guardarCambios() {
        StringBuilder errores = new StringBuilder();

        if (txtNombre.getText().isBlank()) {
            errores.append("- El nombre es obligatorio\n");
        }

        if (txtUbicacion.getText().isBlank()) {
            errores.append("- La ubicación es obligatoria\n");
        }

        if (dpFecha.getValue() == null) {
            errores.append("- Debes elegir una fecha válida\n");
        }

        if (spAforo.getValue() == null || spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos incorrectos",
                    errores.toString()
            );
            return;
        }

        evento.setNombre(txtNombre.getText().trim());
        evento.setUbicacion(txtUbicacion.getText().trim());
        evento.setFecha(dpFecha.getValue().toString());
        evento.setAforo(String.valueOf(spAforo.getValue()));

        if (!cbDestacado.isDisabled()) {
            evento.setDestacado(cbDestacado.isSelected() ? "Sí" : "No");
        }

        try {
            dao.modificar(evento);

            if (alGuardar != null) {
                alGuardar.run();
            }

            cerrarVentana();

        } catch (IOException e) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron guardar los cambios: " + e.getMessage()
            );
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtNombre.getScene().getWindow();
        ventana.close();
    }
}
