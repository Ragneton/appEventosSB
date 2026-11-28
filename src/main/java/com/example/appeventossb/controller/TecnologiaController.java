package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class TecnologiaController {
    private final EventoCSVDAO dao = new EventoCSVDAO();


    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTematica;
    @FXML private ComboBox<String> cmbNivel;
    @FXML private TextField txtUbicacion;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private CheckBox cbInscripcionPre;
    @FXML private ComboBox<String> cmbModalidad;
    @FXML private TextField txtPublicoObj;
    @FXML private TextArea txtDescripcion;
    @FXML private Slider sldInteres;
    @FXML private Slider sldDifusion;
    @FXML private Slider sldOrganizacion;
    @FXML private Label lblInteres;
    @FXML private Label lblDifusion;
    @FXML private Label lblOrganizacion;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Charla", "Taller", "Feria", "Jornada", "Hackaton");
        cmbTipo.setPromptText("Elige una opción");

        cmbNivel.getItems().addAll("Principiante", "Intermedio", "Avanzado");
        cmbNivel.setPromptText("Elige una opción");

        cmbModalidad.getItems().addAll("Presencial", "Online", "Híbrido");
        cmbModalidad.setPromptText("");
        cmbModalidad.setPromptText("");

        dpFecha.setEditable(false);

        spAforo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5000, 500, 50));

        enlazar(sldInteres, lblInteres);
        enlazar(sldDifusion, lblDifusion);
        enlazar(sldOrganizacion, lblOrganizacion);
    }

    // Cada vez que se mueve el slider, actualiza el número de al lado
    private void enlazar(Slider slider, Label etiqueta) {
        slider.valueProperty().addListener((obs, viejo, nuevo) -> etiqueta.setText(String.valueOf(nuevo.intValue())));
    }

    @FXML
    private void guardar() {
        // ---- Validaciones
        StringBuilder errores = new StringBuilder();

        if (txtNombre.getText().isBlank()) {
            errores.append("- El nombre es obligatorio\n");
        }
        if (txtTematica.getText().isBlank()) {
            errores.append("- La temática es obligatoria\n");
        }
        if (txtUbicacion.getText().isBlank()) {
            errores.append("- La ubicación es obligatoria\n");
        }
        if (dpFecha.getValue() == null) {
            errores.append("- Debes elegir una fecha\n");
        }
        if (cmbTipo.getValue() == null) {
            errores.append("- Debes elegir un tipo\n");
        }
        if (cmbNivel.getValue() == null) {
            errores.append("- Debes elegir un nivel\n");
        }
        if (cmbModalidad.getValue() == null) {
            errores.append("- Debes elegir una modalidad\n");
        }
        if (spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }
        if (txtPublicoObj.getText().isBlank()) {
            errores.append("- El público objetivo es obligatorio\n");
        }
        if (txtDescripcion.getText().isBlank()) {
            errores.append("- La descripción es obligatoria\n");
        }

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Faltan datos", errores.toString());
            return;
        }

        // ---- Línea del CSV
        String inscripcion = cbInscripcionPre.isSelected() ? "Sí" : "No";

        String linea = Utilidades.limpiar(txtNombre.getText()) + ";"
                + cmbTipo.getValue() + ";"
                + Utilidades.limpiar(txtUbicacion.getText()) + ";"
                + dpFecha.getValue() + ";"
                + spAforo.getValue() + ";"
                + "-" + ";"                       // Tecnología no tiene "destacado"
                + Utilidades.limpiar(txtTematica.getText()) + ";"
                + cmbNivel.getValue() + ";"
                + inscripcion + ";"
                + cmbModalidad.getValue() + ";"
                + Utilidades.limpiar(txtPublicoObj.getText()) + ";"
                + Utilidades.limpiar(txtDescripcion.getText()) + ";"
                + (int) sldInteres.getValue() + ";"
                + (int) sldDifusion.getValue() + ";"
                + (int) sldOrganizacion.getValue();

        String cabecera = "Nombre;Tipo;Ubicacion;Fecha;Aforo;Destacado;Tematica;Nivel;InscripcionPrevia;Modalidad;PublicoObjetivo;Descripcion;Interes;Difusion;Organizacion";

        // ---- Guardar
        try {
            dao.guardar(EventoCSVDAO.TECNOLOGIA, cabecera, linea);
            Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "El evento se ha guardado correctamente.");
            limpiar();
        } catch (IOException ex) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar: " + ex.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtNombre.clear();
        cmbTipo.setValue(null);
        txtTematica.clear();
        cmbNivel.setValue(null);
        txtUbicacion.clear();
        dpFecha.setValue(null);
        spAforo.getValueFactory().setValue(500);
        cbInscripcionPre.setSelected(false);
        cmbModalidad.setValue(null);
        txtPublicoObj.clear();
        txtDescripcion.clear();
        sldInteres.setValue(5);
        sldDifusion.setValue(5);
        sldOrganizacion.setValue(5);
    }
}