package com.example.appeventossb.dao;

import com.example.appeventossb.model.Evento;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Es la clase que lee y escribe los ficheros CSV.
// Los controladores no saben cómo se guardan los datos: solo le piden al DAO que guarde, lea o modifique.
public class EventoCSVDAO {

    // Un fichero CSV por categoría
    public static final String MUSICA = "musica.csv";
    public static final String TECNOLOGIA = "tecnologia.csv";
    public static final String DEPORTE = "deporte.csv";
    public static final String CULTURA = "cultura.csv";

    // Todas las líneas de todos los CSV empiezan igual. Posición de cada dato común:
    private static final int NOMBRE = 0;
    private static final int TIPO = 1;
    private static final int UBICACION = 2;
    private static final int FECHA = 3;
    private static final int AFORO = 4;
    private static final int DESTACADO = 5;

    // 1. GUARDAR un evento nuevo

    // Añade una línea al final del archivo. Si el archivo es nuevo, escribe antes la cabecera
    public void guardar(String archivo, String cabecera, String linea) throws IOException {
        File fichero = new File(archivo);
        boolean esNuevo = !fichero.exists();

        try (PrintWriter pw = new PrintWriter(new FileWriter(fichero, StandardCharsets.UTF_8, true))) {
            if (esNuevo) {
                pw.println(cabecera);
            }
            pw.println(linea);
        }
    }

    // 2. LEER todos los eventos

    // Lee los cuatro CSV y devuelve todos los eventos juntos
    public List<Evento> leerTodos() throws IOException {
        List<Evento> eventos = new ArrayList<>();
        leerArchivo(eventos, MUSICA, "Música");
        leerArchivo(eventos, TECNOLOGIA, "Tecnología");
        leerArchivo(eventos, DEPORTE, "Deporte");
        leerArchivo(eventos, CULTURA, "Cultura");
        return eventos;
    }

    // Lee un CSV y añade un Evento por cada línea
    private void leerArchivo(List<Evento> destino, String archivo, String categoria) throws IOException {
        Path ruta = Path.of(archivo);
        if (Files.notExists(ruta)) {
            return;   // todavía no se ha guardado ningún evento de esa categoría
        }

        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);

        for (int i = 1; i < lineas.size(); i++) {      // i = 1 salta la cabecera
            if (lineas.get(i).isBlank()) {
                continue;
            }
            String[] columnas = lineas.get(i).split(";", -1);

            // Guardamos también el archivo y el número de línea para poder modificarla después
            destino.add(new Evento(categoria, archivo, i,
                    decodificar(columnas[NOMBRE]), columnas[TIPO], decodificar(columnas[UBICACION]),
                    columnas[FECHA], columnas[AFORO], columnas[DESTACADO]));
        }
    }

    // 3. MODIFICAR un evento existente

    // Cambia SOLO la línea de este evento dentro de su CSV (no añade ninguna línea nueva).
    // Escribe en el CSV los valores que tenga ahora el Evento.
    public void modificar(Evento evento) throws IOException {
        Path ruta = Path.of(evento.getArchivo());
        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);

        // Partimos la línea en columnas, cambiamos las que se pueden modificar y la volvemos a unir.
        // Las demás columnas (descripción, valoraciones...) quedan tal cual.
        String[] columnas = lineas.get(evento.getNumeroLinea()).split(";", -1);
        columnas[NOMBRE] = codificar(evento.getNombre());
        columnas[UBICACION] = codificar(evento.getUbicacion());
        columnas[FECHA] = evento.getFecha();
        columnas[AFORO] = evento.getAforo();
        columnas[DESTACADO] = evento.getDestacado();

        lineas.set(evento.getNumeroLinea(), String.join(";", columnas));
        Files.write(ruta, lineas, StandardCharsets.UTF_8);
    }

    // 4. Textos con caracteres especiales

    // El ; separa las columnas y el salto de línea separa los eventos, así que si el usuario
    // los escribe hay que guardarlos "disfrazados" para no perderlos ni romper el CSV:
    //   \ -> \\      ; -> \p      salto de línea -> \n
    public static String codificar(String texto) {
        return texto.replace("\\", "\\\\")
                .replace(";", "\\p")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    // Hace lo contrario: al leer el CSV devuelve el texto tal y como lo escribió el usuario

    public static String decodificar(String texto) {
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);

            if (c == '\\' && i + 1 < texto.length()) {
                char siguiente = texto.charAt(i + 1);

                if (siguiente == 'p') {
                    resultado.append(';');
                    i++;
                } else if (siguiente == 'n') {
                    resultado.append('\n');
                    i++;
                } else if (siguiente == '\\') {
                    resultado.append('\\');
                    i++;
                } else {
                    // Si no es una secuencia conocida, conservamos la barra
                    resultado.append('\\');
                }
            } else {
                resultado.append(c);
            }
        }

        return resultado.toString();
    }

}