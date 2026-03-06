package com.mycompany.museo_javafx.models;

public class Artista {
    private int id;
    private String nombre;
    private String nacionalidad;
    private String estilo;
    private String tipo; //Le agregue un nuevo stributo pa poder hacer lo de el tipo de artista

    // Constructor actualizado
    public Artista(int id, String nombre, String nacionalidad, String estilo, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
        this.estilo = estilo;
        this.tipo = tipo;
    }

    // Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNacionalidad() { return nacionalidad; }
    public String getEstilo() { return estilo; }
    public String getTipo() { return tipo; } // <-- NUEVO GETTER

    // Setters
    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }
    public void setEstilo(String estilo) { this.estilo = estilo; }
    public void setTipo(String tipo) { this.tipo = tipo; } // <-- NUEVO SETTER
}