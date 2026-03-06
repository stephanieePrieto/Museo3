package com.mycompany.museo_javafx.controller;

import com.mycompany.museo_javafx.util.MySQLConnect;
import com.mycompany.museo_javafx.models.Usuario;
import com.mycompany.museo_javafx.App; // Importamos App para cambiar de ventana
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;

public class AdminUserEditController implements Initializable {

    @FXML private AnchorPane AP1, AP2, AP3;
    // AGREGAMOS txtBuscar AQUÍ
    @FXML private TextField TFN, TFC, TFEliminar, TFID, TFNuevoNombre, TFNuevaContraseña, txtBuscar;
    @FXML private ComboBox<String> CB1;
    @FXML private TableView<Usuario> TV1;
    @FXML private TableColumn<Usuario, Integer> columnaId;
    @FXML private TableColumn<Usuario, String> columnaNombre, columnaContraseña, columnaRol;
    @FXML private Button BVolver;
    @FXML private StackPane SP1;

    private Connection museo;
    
    // Esta es la lisat pa que funcione el buscador
    private ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTabla();
        conectarBaseDatos();
        cargarDatosUsuarios();
        CB1.getItems().addAll("admin", "user");
        
        SP1.setVisible(true);
        AP1.setVisible(false); // Editar
        AP2.setVisible(false); // Eliminar
        AP3.setVisible(false); // Crear

        //
        TV1.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Escribe el ID automáticamente en las cajas de Editar y Eliminar
                TFID.setText(String.valueOf(newSelection.getId()));
                TFEliminar.setText(String.valueOf(newSelection.getId()));
            }
        });
    }

    private void configurarTabla() {
        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaContraseña.setCellValueFactory(new PropertyValueFactory<>("contraseña"));
        columnaRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
    }

    private void conectarBaseDatos() {
        this.museo = MySQLConnect.getConnection();
    }

    // --- CARGAR DATOS Y BUSCADOR ---
    private void cargarDatosUsuarios() {
        listaUsuarios.clear();
        String query = "SELECT * FROM usuarios";
        try (PreparedStatement ps = museo.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                listaUsuarios.add(new Usuario(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("contraseña"),
                    rs.getString("rol")
                ));
            }
            
            // Preparamos el filtro del buscador
            FilteredList<Usuario> datosFiltrados = new FilteredList<>(listaUsuarios, b -> true);
            
            // Conectamos la barra de búsqueda
            txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
                datosFiltrados.setPredicate(usuario -> {
                    if (newValue == null || newValue.isEmpty()) return true;
                    
                    String filtro = newValue.toLowerCase();
                    // Filtra por Nombre, ID o Rol
                    if (usuario.getNombre().toLowerCase().contains(filtro)) return true;
                    if (String.valueOf(usuario.getId()).contains(filtro)) return true;
                    if (usuario.getRol().toLowerCase().contains(filtro)) return true;
                    
                    return false;
                });
            });
            
            // Ordenar, mandamos a la tabla
            SortedList<Usuario> datosOrdenados = new SortedList<>(datosFiltrados);
            datosOrdenados.comparatorProperty().bind(TV1.comparatorProperty());
            TV1.setItems(datosOrdenados);
            
        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudieron cargar los datos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void crearUsuario() {
        String role = CB1.getValue();
        String name = TFN.getText();
        String pass = TFC.getText();

        if (role == null || name.isEmpty() || pass.isEmpty()) {
            mostrarAlerta("Campos vacíos", "¡Ey Angel! Por favor, completa todos los campos.", Alert.AlertType.WARNING);
            return;
        }

        String sql = "INSERT INTO usuarios (nombre, contraseña, rol) VALUES (?, ?, ?)";
        try (PreparedStatement ps = museo.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, pass);
            ps.setString(3, role);
            ps.executeUpdate();
            
            mostrarAlerta("Éxito", "Usuario creado correctamente.", Alert.AlertType.INFORMATION);
            limpiarCampos();
            cargarDatosUsuarios(); // Refresca la tabla al instante
        } catch (SQLException e) {
            mostrarAlerta("Error SQL", "No se pudo crear el usuario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarUsuario() {
        String idStr = TFEliminar.getText().trim();
        if (!esNumeroEntero(idStr)) return;

        int id = Integer.parseInt(idStr);
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (PreparedStatement ps = museo.prepareStatement(sql)) {
            ps.setInt(1, id);
            int deleted = ps.executeUpdate();
            if (deleted > 0) {
                mostrarAlerta("Éxito", "Usuario eliminado.", Alert.AlertType.INFORMATION);
                limpiarCampos();
                cargarDatosUsuarios();
            } else {
                mostrarAlerta("Error", "No se encontró un usuario con ese ID.", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            mostrarAlerta("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML private void modificarNombre() { actualizarCampo("nombre", TFNuevoNombre.getText(), TFID.getText()); }
    @FXML private void modificarContraseña() { actualizarCampo("contraseña", TFNuevaContraseña.getText(), TFID.getText()); }

    private void actualizarCampo(String columna, String nuevoValor, String idStr) {
        if (nuevoValor.isEmpty() || !esNumeroEntero(idStr)) {
            mostrarAlerta("Error", "Datos inválidos. Revisa el ID y el nuevo valor.", Alert.AlertType.ERROR);
            return;
        }
        
        String sql = "UPDATE usuarios SET " + columna + " = ? WHERE id = ?";
        try (PreparedStatement ps = museo.prepareStatement(sql)) {
            ps.setString(1, nuevoValor);
            ps.setInt(2, Integer.parseInt(idStr));
            ps.executeUpdate();
            mostrarAlerta("Éxito", "Actualizado correctamente.", Alert.AlertType.INFORMATION);
            limpiarCampos();
            cargarDatosUsuarios();
        } catch (SQLException e) {
            mostrarAlerta("Error", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private boolean esNumeroEntero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "El ID debe ser un número válido, no letras.", Alert.AlertType.ERROR);
            return false;
        }
    }

    private void limpiarCampos() {
        TFN.clear(); TFC.clear(); TFEliminar.clear(); 
        TFID.clear(); TFNuevoNombre.clear(); TFNuevaContraseña.clear();
        CB1.getSelectionModel().clearSelection();
    }

    
    @FXML
    private void cambiarAdminView() {
        try {
            // Te regresa a la pantalla de login (
            App.setRoot("login"); 
        } catch (IOException e) {
            System.out.println("Error al regresar: " + e.getMessage());
        }
    }

    
    @FXML private void cambiarAgregar() { alternarPaneles(false, false, true); }
    @FXML private void cambiarEliminar() { alternarPaneles(false, true, false); }
    @FXML private void cambiarEditar() { alternarPaneles(true, false, false); }

    private void alternarPaneles(boolean p1, boolean p2, boolean p3) {
        AP1.setVisible(p1); // Editar
        AP2.setVisible(p2); // Eliminar
        AP3.setVisible(p3); // Agregar
    } 
}