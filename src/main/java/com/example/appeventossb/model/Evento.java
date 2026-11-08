package com.example.appeventossb.model;

public class Evento {

    // Estos datos no cambian nunca
    private final String categoria;
    private final String tipo;
    private final String archivo;      // CSV
    private final int numeroLinea;     // línea de ese CSV donde está

    // Estos datos se pueden modificar desde el listado
    private String nombre;
    private String ubicacion;
    private String fecha;
    private String aforo;
    private String destacado;

    public Evento(String categoria, String archivo, int numeroLinea, String nombre, String tipo,
                  String ubicacion, String fecha, String aforo, String destacado) {
        this.categoria = categoria;
        this.archivo = archivo;
        this.numeroLinea = numeroLinea;
        this.nombre = nombre;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.fecha = fecha;
        this.aforo = aforo;
        this.destacado = destacado;
    }

    // Getters
    public String getCategoria() { return categoria; }
    public String getTipo()      { return tipo; }
    public String getArchivo()   { return archivo; }
    public int getNumeroLinea()  { return numeroLinea; }
    public String getNombre()    { return nombre; }
    public String getUbicacion() { return ubicacion; }
    public String getFecha()     { return fecha; }
    public String getAforo()     { return aforo; }
    public String getDestacado() { return destacado; }

    // Setters
    public void setNombre(String nombre)       { this.nombre = nombre; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public void setFecha(String fecha)         { this.fecha = fecha; }
    public void setAforo(String aforo)         { this.aforo = aforo; }
    public void setDestacado(String destacado) { this.destacado = destacado; }
}