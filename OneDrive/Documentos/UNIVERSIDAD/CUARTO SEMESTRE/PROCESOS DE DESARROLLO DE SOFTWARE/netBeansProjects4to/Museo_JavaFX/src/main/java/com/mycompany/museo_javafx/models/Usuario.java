package com.mycompany.museo_javafx.models;

/**
 * La clase Usuario representa la entidad de usuario para el sistema del Museo.
 * Es compatible con JavaFX TableView y la base de datos MySQL.
 */
public class Usuario {
    private int id;
    private String nombre;
    private String contraseña;
    private String rol;

    /**
     * Constructor completo para inicializar un usuario.* @param id Identificador único (Primary Key en la BD).
     * @param id
     * @param nombre Nombre de inicio de sesión.
     * @param contraseña Clave de acceso.
     * @param rol Tipo de privilegios (admin/user).
     */
    public Usuario(int id, String nombre, String contraseña, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.contraseña = contraseña;
        this.rol = rol;
    }

    // --- Getters ---
    // Nota: JavaFX usa estos métodos para llenar las columnas de la tabla.

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContraseña() {
        return contraseña;
    }

    public String getRol() {
        return rol;
    }

    // --- Setters ---

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    /**
     * Método opcional útil para depuración en consola.
     * @return 
     */
    @Override
    public String toString() {
        return "Usuario{" + "id=" + id + ", nombre=" + nombre + ", rol=" + rol + '}';
    }
}
