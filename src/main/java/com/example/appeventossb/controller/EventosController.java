package com.example.appeventossb.controller;

import com.example.appeventossb.Utilidades;
import com.example.appeventossb.model.Evento;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class EventosController {

    // Todas las líneas de los CSV empiezan igual:
    //   posición 0 = Nombre, 1 = Tipo, 2 = Ubicación, 3 = Fecha, 4 = Aforo, 5 = Destacado
    // Lo que va después (descripción, valoraciones...) cambia según la categoría y aquí no se toca.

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
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colUbicacion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUbicacion()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha()));
        colAforo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAforo()));
        colDestacado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestacado()));

        spAforo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100000, 500, 50));

        // Leemos los cuatro CSV y metemos todos los eventos en una misma lista
        ObservableList<Evento> eventos = FXCollections.observableArrayList();
        leerCsv(eventos, "musica.csv", "Música");
        leerCsv(eventos, "tecnologia.csv", "Tecnología");
        leerCsv(eventos, "deporte.csv", "Deporte");
        leerCsv(eventos, "cultura.csv", "Cultura");

        tablaEventos.setItems(eventos);
        lblTotal.setText("Total de eventos: " + eventos.size());

        // Cada vez que se selecciona otra fila (o ninguna), se actualiza el formulario
        tablaEventos.getSelectionModel().selectedItemProperty()
                .addListener((obs, viejo, nuevo) -> mostrarEnFormulario(nuevo));
    }

    // Lee un CSV y crea un Evento por cada línea
    private void leerCsv(ObservableList<Evento> destino, String archivo, String categoria) {
        Path ruta = Path.of(archivo);
        if (Files.notExists(ruta)) {
            return;   // todavía no se ha guardado ningún evento de esa categoría
        }

        try {
            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);

            for (int i = 1; i < lineas.size(); i++) {      // i = 1 salta la cabecera
                if (lineas.get(i).isBlank()) {
                    continue;
                }
                String[] c = lineas.get(i).split(";", -1);

                // Guardamos también el archivo y el número de línea para poder modificarla después
                destino.add(new Evento(categoria, archivo, i, c[0], c[1], c[2], c[3], c[4], c[5]));
            }
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo leer " + archivo + ": " + e.getMessage());
        }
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

        // ---- Nuevos valores
        String nombre = Utilidades.limpiar(txtNombre.getText());
        String ubicacion = Utilidades.limpiar(txtUbicacion.getText());
        String fecha = dpFecha.getValue().toString();
        String aforo = String.valueOf(spAforo.getValue());

        String destacado = "-";                         // si no tiene destacado (Tecnología), se queda en "-"
        if (!cbDestacado.isDisabled()) {
            destacado = cbDestacado.isSelected() ? "Sí" : "No";
        }

        // ---- Guardar primero en el CSV y, si sale bien, actualizar la tabla
        try {
            actualizarLineaCsv(evento, nombre, ubicacion, fecha, aforo, destacado);

            evento.setNombre(nombre);
            evento.setUbicacion(ubicacion);
            evento.setFecha(fecha);
            evento.setAforo(aforo);
            evento.setDestacado(destacado);
            tablaEventos.refresh();

            Utilidades.mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "El evento se ha modificado correctamente.");
        } catch (IOException e) {
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar: " + e.getMessage());
        }
    }

    // Cambia SOLO la línea de este evento dentro de su CSV (no añade ninguna línea nueva)
    private void actualizarLineaCsv(Evento evento, String nombre, String ubicacion, String fecha,
                                    String aforo, String destacado) throws IOException {
        Path ruta = Path.of(evento.getArchivo());
        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);

        // Partimos la línea en columnas, cambiamos las que se pueden modificar y la volvemos a unir.
        // Las demás columnas (descripción, valoraciones...) quedan tal cual.
        String[] c = lineas.get(evento.getNumeroLinea()).split(";", -1);
        c[0] = nombre;
        c[2] = ubicacion;
        c[3] = fecha;
        c[4] = aforo;
        c[5] = destacado;

        lineas.set(evento.getNumeroLinea(), String.join(";", c));
        Files.write(ruta, lineas, StandardCharsets.UTF_8);
    }

    @FXML
    private void cancelar() {
        // Al quedarse sin selección, el listener desactiva el formulario
        tablaEventos.getSelectionModel().clearSelection();
    }
}