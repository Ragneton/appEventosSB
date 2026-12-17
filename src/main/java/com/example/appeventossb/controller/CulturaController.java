
package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import com.example.appeventossb.model.Evento;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;

public class CulturaController {

    private final EventoCSVDAO dao = new EventoCSVDAO();

    private Evento eventoEnEdicion;

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtUbicacion;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private TextField txtPublicoObj;
    @FXML private ComboBox<String> cmbModalidad;
    @FXML private CheckBox cbGratis;
    @FXML private CheckBox cbDestacado;
    @FXML private TextArea txtDescripcion;
    @FXML private Slider sldInteres;
    @FXML private Slider sldDifusion;
    @FXML private Slider sldOrganizacion;
    @FXML private Label lblInteres;
    @FXML private Label lblDifusion;
    @FXML private Label lblOrganizacion;

    @FXML
    public void initialize() {
        Utilidades.prepararCombo(cmbTipo, "Exposición", "Teatro", "Cine", "Feria", "Encuentro cultural");
        Utilidades.prepararCombo(cmbModalidad, "Presencial", "Online", "Híbrido");

        Utilidades.prepararFecha(dpFecha);
        Utilidades.prepararAforo(spAforo, 100000);

        Utilidades.enlazar(sldInteres, lblInteres);
        Utilidades.enlazar(sldDifusion, lblDifusion);
        Utilidades.enlazar(sldOrganizacion, lblOrganizacion);
    }

    public void setEvento(Evento evento) {
        eventoEnEdicion = evento;

        txtNombre.setText(evento.getNombre());
        cmbTipo.setValue(evento.getTipo());
        txtUbicacion.setText(evento.getUbicacion());
        dpFecha.setValue(LocalDate.parse(evento.getFecha()));
        spAforo.getValueFactory().setValue(Integer.parseInt(evento.getAforo()));
        cbDestacado.setSelected("Sí".equalsIgnoreCase(evento.getDestacado()));
    }

    @FXML
    private void guardar() {

        StringBuilder errores = new StringBuilder();

        if (txtNombre.getText().isBlank()) {
            errores.append("- El nombre es obligatorio\n");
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

        if (spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }

        // Validaciones adicionales únicamente al crear un evento.
        if (eventoEnEdicion == null) {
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

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Faltan datos",
                    errores.toString()
            );
            return;
        }

        // ---- Modificar evento existente
        if (eventoEnEdicion != null) {
            eventoEnEdicion.setNombre(txtNombre.getText());
            eventoEnEdicion.setUbicacion(txtUbicacion.getText());
            eventoEnEdicion.setFecha(dpFecha.getValue().toString());
            eventoEnEdicion.setAforo(String.valueOf(spAforo.getValue()));
            eventoEnEdicion.setDestacado(cbDestacado.isSelected() ? "Sí" : "No");

            try {
                dao.modificar(eventoEnEdicion);

                Utilidades.mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Modificado",
                        "El evento se ha modificado correctamente."
                );

                limpiar();

            } catch (IOException ex) {
                Utilidades.mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No se pudo modificar: " + ex.getMessage()
                );
            }

            return;
        }

        // ---- Crear evento nuevo
        String gratis = cbGratis.isSelected() ? "Sí" : "No";
        String destacado = cbDestacado.isSelected() ? "Sí" : "No";

        String linea = EventoCSVDAO.codificar(txtNombre.getText()) + ";"
                + cmbTipo.getValue() + ";"
                + EventoCSVDAO.codificar(txtUbicacion.getText()) + ";"
                + dpFecha.getValue() + ";"
                + spAforo.getValue() + ";"
                + destacado + ";"
                + EventoCSVDAO.codificar(txtPublicoObj.getText()) + ";"
                + cmbModalidad.getValue() + ";"
                + gratis + ";"
                + EventoCSVDAO.codificar(txtDescripcion.getText()) + ";"
                + (int) sldInteres.getValue() + ";"
                + (int) sldDifusion.getValue() + ";"
                + (int) sldOrganizacion.getValue();

        String cabecera = "Nombre;Tipo;Ubicacion;Fecha;Aforo;Destacado;PublicoObjetivo;Modalidad;Gratuito;Descripcion;Interes;Difusion;Organizacion";

        try {
            dao.guardar(EventoCSVDAO.CULTURA, cabecera, linea);

            Utilidades.mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Guardado",
                    "El evento se ha guardado correctamente."
            );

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
        txtUbicacion.clear();
        dpFecha.setValue(null);
        spAforo.getValueFactory().setValue(500);
        txtPublicoObj.clear();
        cmbModalidad.setValue(null);
        cbGratis.setSelected(false);
        cbDestacado.setSelected(false);
        txtDescripcion.clear();
        sldInteres.setValue(5);
        sldDifusion.setValue(5);
        sldOrganizacion.setValue(5);

        eventoEnEdicion = null;
    }
}
