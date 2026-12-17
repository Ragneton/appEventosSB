package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.dao.EventoCSVDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.componentes.CampoTextoValidado;
import org.example.componentes.SelectorCategoria;
import org.example.componentes.ValoracionEvento;

import java.io.IOException;

import com.example.appeventossb.model.Evento;
import java.time.LocalDate;

public class MusicaController {
    private final EventoCSVDAO dao = new EventoCSVDAO();
    private Evento eventoEnEdicion;

    // Cada campo se llama igual que su fx:id del FXML
    @FXML private CampoTextoValidado campoNombre;
    @FXML private TextField txtUbicacion;
    @FXML private SelectorCategoria cmbTipo;
    @FXML private ComboBox<String> cmbPublico;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private ToggleGroup grupoModalidad;
    @FXML private RadioButton rbPresencial;
    @FXML private CheckBox cbDestacado;
    @FXML private TextArea txtDescripcion;
    @FXML private ValoracionEvento sldInteres;
    @FXML private Slider sldDifusion;
    @FXML private Slider sldOrganizacion;
    @FXML private Label lblDifusion;
    @FXML private Label lblOrganizacion;

    // Se ejecuta solo al cargar la vista: rellena listas y conecta sliders
    @FXML
    public void initialize() {
        cmbTipo.setCategorias("Concierto", "Festival", "Recital");
        cmbTipo.setTextoAyuda("Selecciona un tipo");
        Utilidades.prepararCombo(cmbPublico, "Todos los públicos", "Adultos", "Jóvenes", "Infantil");

        Utilidades.prepararFecha(dpFecha);
        Utilidades.prepararAforo(spAforo, 100000);

        Utilidades.enlazar(sldDifusion, lblDifusion);
        Utilidades.enlazar(sldOrganizacion, lblOrganizacion);

        // Comprobacion de que esta conectado realmente
        campoNombre.setOnValidacion(event -> {
            System.out.println("Se ha validado el nombre del evento.");
        });
    }

    @FXML
    private void guardar() {
        // ---- Validaciones
        StringBuilder errores = new StringBuilder();

        if (!campoNombre.validar()) {
            errores.append("- El nombre es obligatorio\n");
        }
        if (txtUbicacion.getText().isBlank()) {
            errores.append("- El lugar es obligatorio\n");
        }
        if (dpFecha.getValue() == null) {
            errores.append("- Debes elegir una fecha\n");
        }
        if (cmbTipo.getCategoriaSeleccionada() == null) {
            errores.append("- Debes elegir un tipo\n");
        }

        // Estas validaciones solo son necesarias al crear un evento.
        if (eventoEnEdicion == null) {
            if (cmbPublico.getValue() == null) {
                errores.append("- Debes elegir un público\n");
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

        String destacado = cbDestacado.isSelected() ? "Sí" : "No";

        try {
            // ---- Modificar evento existente
            if (eventoEnEdicion != null) {
                eventoEnEdicion.setNombre(campoNombre.getTexto());
                eventoEnEdicion.setUbicacion(txtUbicacion.getText());
                eventoEnEdicion.setFecha(dpFecha.getValue().toString());
                eventoEnEdicion.setAforo(String.valueOf(spAforo.getValue()));
                eventoEnEdicion.setDestacado(destacado);

                dao.modificar(eventoEnEdicion);

                eventoEnEdicion = null;

                Utilidades.mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Modificado",
                        "El evento se ha modificado correctamente."
                );

            } else {
                // ---- Crear evento nuevo
                RadioButton modalidad = (RadioButton) grupoModalidad.getSelectedToggle();

                String linea = EventoCSVDAO.codificar(campoNombre.getTexto()) + ";"
                        + cmbTipo.getCategoriaSeleccionada() + ";"
                        + EventoCSVDAO.codificar(txtUbicacion.getText()) + ";"
                        + dpFecha.getValue() + ";"
                        + spAforo.getValue() + ";"
                        + destacado + ";"
                        + cmbPublico.getValue() + ";"
                        + modalidad.getText() + ";"
                        + EventoCSVDAO.codificar(txtDescripcion.getText()) + ";"
                        + sldInteres.getValoracion() + ";"
                        + (int) sldDifusion.getValue() + ";"
                        + (int) sldOrganizacion.getValue();

                String cabecera = "Nombre;Tipo;Ubicacion;Fecha;Aforo;Destacado;Publico;Modalidad;Descripcion;Interes;Difusion;Organizacion";

                dao.guardar(EventoCSVDAO.MUSICA, cabecera, linea);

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
        campoNombre.setTexto("");
        txtUbicacion.clear();
        txtDescripcion.clear();
        cmbTipo.setCategoriaSeleccionada(null);
        cmbPublico.setValue(null);
        dpFecha.setValue(null);
        spAforo.getValueFactory().setValue(500);
        rbPresencial.setSelected(true);
        cbDestacado.setSelected(false);
        sldInteres.setValoracion(5);
        sldDifusion.setValue(5);
        sldOrganizacion.setValue(5);
    }

    public void setEvento(Evento evento) {
        eventoEnEdicion = evento;

        campoNombre.setTexto(evento.getNombre());
        txtUbicacion.setText(evento.getUbicacion());
        cmbTipo.setCategoriaSeleccionada(evento.getTipo());
        dpFecha.setValue(LocalDate.parse(evento.getFecha()));
        spAforo.getValueFactory().setValue(Integer.parseInt(evento.getAforo()));
        cbDestacado.setSelected(evento.getDestacado().equalsIgnoreCase("Sí"));
    }
}