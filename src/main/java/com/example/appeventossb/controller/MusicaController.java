package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class MusicaController {
    private final EventoCSVDAO dao = new EventoCSVDAO();

    // Cada campo se llama igual que su fx:id del FXML
    @FXML private TextField txtNombre;
    @FXML private TextField txtUbicacion;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbPublico;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private ToggleGroup grupoModalidad;
    @FXML private RadioButton rbPresencial;
    @FXML private CheckBox cbDestacado;
    @FXML private TextArea txtDescripcion;
    @FXML private Slider sldInteres;
    @FXML private Slider sldDifusion;
    @FXML private Slider sldOrganizacion;
    @FXML private Label lblInteres;
    @FXML private Label lblDifusion;
    @FXML private Label lblOrganizacion;

    // Se ejecuta solo al cargar la vista: rellena listas y conecta sliders
    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Concierto", "Festival", "Recital");
        cmbTipo.setPromptText("Elige una opción");

        cmbPublico.getItems().addAll("Todos los públicos", "Adultos", "Jóvenes", "Infantil");
        cmbPublico.setPromptText("Elige una opción");

        //Esto hace que en el campo de la fecha no se pueda escribir
        dpFecha.setEditable(false);

        spAforo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100000, 500, 50));

        enlazar(sldInteres, lblInteres);
        enlazar(sldDifusion, lblDifusion);
        enlazar(sldOrganizacion, lblOrganizacion);
    }

    // Cada vez que se mueve el slider, actualiza el número de al lado
    private void enlazar(Slider slider, Label etiqueta) {
        slider.valueProperty().addListener((obs, viejo, nuevo) ->
                etiqueta.setText(String.valueOf(nuevo.intValue())));
    }

    @FXML
    private void guardar() {
        // ---- Validaciones
        StringBuilder errores = new StringBuilder();

        if (txtNombre.getText().isBlank()) {
            errores.append("- El nombre es obligatorio\n");
        }
        if (txtUbicacion.getText().isBlank()) {
            errores.append("- El lugar es obligatorio\n");
        }
        if (dpFecha.getValue() == null) {
            errores.append("- Debes elegir una fecha\n");
        }
        if (cmbTipo.getValue() == null) {
            errores.append("- Debes elegir un tipo\n");
        }
        if (cmbPublico.getValue() == null) {
            errores.append("- Debes elegir un público\n");
        }
        if (spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }
        if (txtDescripcion.getText().isBlank()) {
            errores.append("- La descripción es obligatoria\n");
        }

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Faltan datos", errores.toString());
            return;
        }

        // ---- Línea del CSV
        RadioButton modalidad = (RadioButton) grupoModalidad.getSelectedToggle();
        String destacado = cbDestacado.isSelected() ? "Sí" : "No";

        String linea = Utilidades.limpiar(txtNombre.getText()) + ";"
                + cmbTipo.getValue() + ";"
                + Utilidades.limpiar(txtUbicacion.getText()) + ";"
                + dpFecha.getValue() + ";"
                + spAforo.getValue() + ";"
                + destacado + ";"
                + cmbPublico.getValue() + ";"
                + modalidad.getText() + ";"
                + Utilidades.limpiar(txtDescripcion.getText()) + ";"
                + (int) sldInteres.getValue() + ";"
                + (int) sldDifusion.getValue() + ";"
                + (int) sldOrganizacion.getValue();

        String cabecera = "Nombre;Tipo;Ubicacion;Fecha;Aforo;Destacado;Publico;Modalidad;Descripcion;Interes;Difusion;Organizacion";
        // ---- Guardar
        try {
            dao.guardar(EventoCSVDAO.MUSICA, cabecera, linea);
            Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "El evento se ha guardado correctamente.");
            limpiar();
        } catch (IOException ex) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar: " + ex.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtNombre.clear();
        txtUbicacion.clear();
        txtDescripcion.clear();
        cmbTipo.setValue(null);
        cmbPublico.setValue(null);
        dpFecha.setValue(null);
        spAforo.getValueFactory().setValue(500);
        rbPresencial.setSelected(true);
        cbDestacado.setSelected(false);
        sldInteres.setValue(5);
        sldDifusion.setValue(5);
        sldOrganizacion.setValue(5);
    }
}