package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.model.Evento;
import com.example.appeventossb.dao.EventoCSVDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.time.LocalDate;

public class EventosController {

    // El DAO es quien lee y escribe los CSV
    private final EventoCSVDAO dao = new EventoCSVDAO();

    // ---- Tabla
    @FXML private TableView<Evento> tablaEventos;
    @FXML private TableColumn<Evento, String> colCategoria;
    @FXML private TableColumn<Evento, String> colNombre;
    @FXML private TableColumn<Evento, String> colTipo;
    @FXML private TableColumn<Evento, String> colUbicacion;
    @FXML private TableColumn<Evento, String> colFecha;
    @FXML private TableColumn<Evento, String> colAforo;
    @FXML private TableColumn<Evento, String> colDestacado;
    @FXML private Label lblTotal;

    // ---- Formulario de modificación
    @FXML private GridPane formulario;
    @FXML private TextField txtNombre;
    @FXML private TextField txtUbicacion;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spAforo;
    @FXML private CheckBox cbDestacado;

    @FXML
    public void initialize() {
        // Qué dato del Evento muestra cada columna
        colCategoria.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCategoria()));
        colNombre.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getNombre()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colUbicacion.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getUbicacion()));
        colFecha.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getFecha()));
        colAforo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getAforo()));
        colDestacado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDestacado()));

        spAforo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100000, 500, 50));

        // Le pedimos los eventos al DAO y los metemos en la tabla
        ObservableList<Evento> eventos = FXCollections.observableArrayList();
        try {
            eventos.addAll(dao.leerTodos());
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron leer los eventos: " + e.getMessage());
        }

        tablaEventos.setItems(eventos);
        lblTotal.setText("Total de eventos: " + eventos.size());

        // Cada vez que se selecciona otra fila (o ninguna), se actualiza el formulario
        tablaEventos.getSelectionModel().selectedItemProperty()
                .addListener((obs, viejo, nuevo) -> mostrarEnFormulario(nuevo));
    }

    // Rellena el formulario con el evento seleccionado (o lo desactiva si no hay ninguno)
    private void mostrarEnFormulario(Evento evento) {
        if (evento == null) {
            formulario.setDisable(true);
            return;
        }

        formulario.setDisable(false);
        txtNombre.setText(evento.getNombre());
        txtUbicacion.setText(evento.getUbicacion());
        dpFecha.setValue(LocalDate.parse(evento.getFecha()));
        spAforo.getValueFactory().setValue(Integer.parseInt(evento.getAforo()));

        // Tecnología guarda un "-" en destacado: en ese caso el CheckBox se desactiva
        cbDestacado.setDisable(evento.getDestacado().equals("-"));
        cbDestacado.setSelected(evento.getDestacado().equals("Sí"));
    }

    @FXML
    private void guardarCambios() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();
        if (evento == null) {
            return;
        }

        // ---- Validaciones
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
        if (spAforo.getValue() <= 0) {
            errores.append("- El aforo debe ser mayor que 0\n");
        }

        if (errores.length() > 0) {
            Utilidades.mostrarAlerta(Alert.AlertType.WARNING, "Faltan datos", errores.toString());
            return;
        }

        // ---- Ponemos los nuevos valores en el Evento
        evento.setNombre(Utilidades.limpiar(txtNombre.getText()));
        evento.setUbicacion(Utilidades.limpiar(txtUbicacion.getText()));
        evento.setFecha(dpFecha.getValue().toString());
        evento.setAforo(String.valueOf(spAforo.getValue()));

        // Si no tiene destacado (Tecnología) se queda en "-"
        if (!cbDestacado.isDisabled()) {
            evento.setDestacado(cbDestacado.isSelected() ? "Sí" : "No");
        }

        // ---- El DAO escribe el cambio en el CSV
        try {
            dao.modificar(evento);
            tablaEventos.refresh();
            Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "El evento se ha modificado correctamente.");
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        // Al quedarse sin selección, el listener desactiva el formulario
        tablaEventos.getSelectionModel().clearSelection();
    }
}