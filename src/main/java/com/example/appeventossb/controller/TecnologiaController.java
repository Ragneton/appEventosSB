
package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import com.example.appeventossb.model.Evento;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;

public class TecnologiaController {
    private final EventoCSVDAO dao = new EventoCSVDAO();

    private Evento eventoEnEdicion;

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
        Utilidades.prepararCombo(cmbTipo, "Charla", "Taller", "Feria", "Jornada", "Hackaton");
        Utilidades.prepararCombo(cmbNivel, "Principiante", "Intermedio", "Avanzado");
        Utilidades.prepararCombo(cmbModalidad, "Presencial", "Online", "Híbrido");

        Utilidades.prepararFecha(dpFecha);
        Utilidades.prepararAforo(spAforo, 5000);

        Utilidades.enlazar(sldInteres, lblInteres);
        Utilidades.enlazar(sldDifusion, lblDifusion);
        Utilidades.enlazar(sldOrganizacion, lblOrganizacion);
    }

    // Carga los datos del evento seleccionado para modificarlo
    public void setEvento(Evento evento) {
        eventoEnEdicion = evento;

        txtNombre.setText(evento.getNombre());
        cmbTipo.setValue(evento.getTipo());
        txtUbicacion.setText(evento.getUbicacion());
        dpFecha.setValue(LocalDate.parse(evento.getFecha()));
        spAforo.getValueFactory().setValue(Integer.parseInt(evento.getAforo()));
    }

    @FXML
    private void guardar() {
        // ---- Validaciones
        StringBuilder errores = new StringBuilder();

        if (txtNombre.getText().isBlank()) {
            errores.append("- El nombre es obligatorio\n");
        }

        // Estos campos solo se validan al crear un evento
        if (eventoEnEdicion == null) {
            if (txtTematica.getText().isBlank()) {
                errores.append("- La temática es obligatoria\n");
            }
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

        if (eventoEnEdicion == null) {
            if (cmbNivel.getValue() == null) {
                errores.append("- Debes elegir un nivel\n");
            }
            if (cmbModalidad.getValue() == null) {
                errores.append("- Debes elegir una modalidad\n");
            }
            if (txtPublicoObj.getText().isBlank()) {
                errores.append("- El público objetivo es obligatorio\n");
            }
            if (txtDescripcion.getText().isBlank()) {
                errores.append("- La descripción es obligatoria\n");
            }
        }

        if (spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Faltan datos",
                    errores.toString()
            );
            return;
        }

        try {
            // ---- Modificar evento existente
            if (eventoEnEdicion != null) {
                eventoEnEdicion.setNombre(txtNombre.getText());
                eventoEnEdicion.setUbicacion(txtUbicacion.getText());
                eventoEnEdicion.setFecha(dpFecha.getValue().toString());
                eventoEnEdicion.setAforo(String.valueOf(spAforo.getValue()));

                dao.modificar(eventoEnEdicion);

                eventoEnEdicion = null;

                Utilidades.mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Modificado",
                        "El evento se ha modificado correctamente."
                );

            } else {
                // ---- Crear evento nuevo
                String inscripcion = cbInscripcionPre.isSelected() ? "Sí" : "No";

                String linea = EventoCSVDAO.codificar(txtNombre.getText()) + ";"
                        + cmbTipo.getValue() + ";"
                        + EventoCSVDAO.codificar(txtUbicacion.getText()) + ";"
                        + dpFecha.getValue() + ";"
                        + spAforo.getValue() + ";"
                        + "-" + ";"
                        + EventoCSVDAO.codificar(txtTematica.getText()) + ";"
                        + cmbNivel.getValue() + ";"
                        + inscripcion + ";"
                        + cmbModalidad.getValue() + ";"
                        + EventoCSVDAO.codificar(txtPublicoObj.getText()) + ";"
                        + EventoCSVDAO.codificar(txtDescripcion.getText()) + ";"
                        + (int) sldInteres.getValue() + ";"
                        + (int) sldDifusion.getValue() + ";"
                        + (int) sldOrganizacion.getValue();

                String cabecera = "Nombre;Tipo;Ubicacion;Fecha;Aforo;Destacado;Tematica;Nivel;InscripcionPrevia;Modalidad;PublicoObjetivo;Descripcion;Interes;Difusion;Organizacion";

                dao.guardar(EventoCSVDAO.TECNOLOGIA, cabecera, linea);

                Utilidades.mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Guardado",
                        "El evento se ha guardado correctamente."
                );
            }

            limpiar();

        } catch (IOException ex) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo guardar: " + ex.getMessage()
            );
        }
    }

    @FXML
    private void confirmarLimpiar() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar limpieza");
        confirmacion.setHeaderText("¿Quieres limpiar el formulario?");
        confirmacion.setContentText(
                "Se perderán todos los datos que hayas introducido."
        );

        confirmacion.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.NO
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.YES) {
                limpiar();
            }
        });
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
