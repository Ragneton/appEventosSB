package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.model.Evento;
import com.example.appeventossb.dao.EventoCSVDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.IOException;
import java.util.function.Consumer;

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

    private Consumer<Evento> navegarEdicion;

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

        // Le pedimos los eventos al DAO y los metemos en la tabla
        ObservableList<Evento> eventos = FXCollections.observableArrayList();
        try {
            eventos.addAll(dao.leerTodos());
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron leer los eventos: " + e.getMessage());
        }

        tablaEventos.setItems(eventos);
        lblTotal.setText("Total de eventos: " + eventos.size());
    }

    @FXML
    private void modificarEvento() {
        Evento evento = tablaEventos.getSelectionModel().getSelectedItem();

        if (evento == null) {
            Utilidades.mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un evento",
                    "Debes seleccionar un evento de la tabla."
            );
            return;
        }

        if (navegarEdicion != null) {
            navegarEdicion.accept(evento);
        }
    }


    public void setNavegarEdicion(Consumer<Evento> navegarEdicion) {
        this.navegarEdicion = navegarEdicion;
    }
}