package com.mycompany.museo_javafx.controller;

import com.mycompany.museo_javafx.models.Artista;
import com.mycompany.museo_javafx.util.MySQLConnect;
import com.mycompany.museo_javafx.App;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ArtistasController implements Initializable {

    @FXML private TextField txtNombre, txtNacionalidad, txtEstilo, txtBuscar;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TableView<Artista> tblArtistas;
    @FXML private TableColumn<Artista, String> colNombre, colNacionalidad, colEstilo, colTipo;

    private ObservableList<Artista> listaArtistas = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbTipo.getItems().addAll("Pintor", "Escultor", "Músico", "Fotógrafo", "Arquitecto", "Otro");

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNacionalidad.setCellValueFactory(new PropertyValueFactory<>("nacionalidad"));
        colEstilo.setCellValueFactory(new PropertyValueFactory<>("estilo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        
        cargarArtistas(); 

        tblArtistas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtNombre.setText(newSelection.getNombre());
                txtNacionalidad.setText(newSelection.getNacionalidad());
                txtEstilo.setText(newSelection.getEstilo());
                cbTipo.setValue(newSelection.getTipo());
            }
        });
    }

    private void cargarArtistas() {
        listaArtistas.clear();
        try {
            Connection con = MySQLConnect.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM artistas");
            while (rs.next()) {
                listaArtistas.add(new Artista(rs.getInt("id"), rs.getString("nombre"), 
                                             rs.getString("nacionalidad"), rs.getString("estilo"), rs.getString("tipo")));
            }
            
            FilteredList<Artista> datosFiltrados = new FilteredList<>(listaArtistas, b -> true);
            
            txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
                datosFiltrados.setPredicate(artista -> {
                    if (newValue == null || newValue.isEmpty()) return true;
                    String filtro = newValue.toLowerCase();
                    
                    if (artista.getNombre().toLowerCase().contains(filtro)) return true;
                    if (artista.getNacionalidad().toLowerCase().contains(filtro)) return true;
                    if (artista.getEstilo().toLowerCase().contains(filtro)) return true;
                    if (artista.getTipo() != null && artista.getTipo().toLowerCase().contains(filtro)) return true;
                    
                    return false;
                });
            });
            
            SortedList<Artista> datosOrdenados = new SortedList<>(datosFiltrados);
            datosOrdenados.comparatorProperty().bind(tblArtistas.comparatorProperty());
            tblArtistas.setItems(datosOrdenados);
            
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    private void guardarArtista() {
        if (txtNombre.getText().isEmpty() || txtNacionalidad.getText().isEmpty() || 
            txtEstilo.getText().isEmpty() || cbTipo.getValue() == null) {
            mostrarAlerta("Campos Vacíos", "¡Llena todo animal! Incluyendo el Tipo de Artista.", Alert.AlertType.WARNING);
            return; 
        }

        try {
            Connection con = MySQLConnect.getConnection();
            String sql = "INSERT INTO artistas (nombre, nacionalidad, estilo, tipo) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtNombre.getText());
            ps.setString(2, txtNacionalidad.getText());
            ps.setString(3, txtEstilo.getText());
            ps.setString(4, cbTipo.getValue());
            ps.executeUpdate();
            
            mostrarAlerta("Éxito", "Artista agregado correctamente al catálogo.", Alert.AlertType.INFORMATION);
            cargarArtistas();
            limpiarArtista(); 
        } catch (SQLException e) { 
            e.printStackTrace();
            mostrarAlerta("Error de BD", "Hubo un problema al conectar con la base de datos.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void editarArtista() {
        Artista seleccionado = tblArtistas.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            try {
                Connection con = MySQLConnect.getConnection();
                String sql = "UPDATE artistas SET nombre=?, nacionalidad=?, estilo=?, tipo=? WHERE id=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, txtNombre.getText());
                ps.setString(2, txtNacionalidad.getText());
                ps.setString(3, txtEstilo.getText());
                ps.setString(4, cbTipo.getValue());
                ps.setInt(5, seleccionado.getId());
                ps.executeUpdate();
                
                mostrarAlerta("Éxito", "Artista actualizado.", Alert.AlertType.INFORMATION);
                cargarArtistas();
                limpiarArtista();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            mostrarAlerta("Atención", "Selecciona un artista de la tabla para editar.", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void eliminarArtista() {
        Artista seleccionado = tblArtistas.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            try {
                Connection con = MySQLConnect.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM artistas WHERE id = ?");
                ps.setInt(1, seleccionado.getId());
                ps.executeUpdate();
                
                mostrarAlerta("Éxito", "Artista eliminado.", Alert.AlertType.INFORMATION);
                cargarArtistas();
                limpiarArtista();
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            mostrarAlerta("Atención", "Selecciona un artista de la tabla para eliminar.", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void limpiarArtista() {
        txtNombre.clear();
        txtNacionalidad.clear();
        txtEstilo.clear();
        cbTipo.getSelectionModel().clearSelection(); 
        tblArtistas.getSelectionModel().clearSelection();
    }

    // EL MÉTODO QUE ESTABA DANDO LATA (Ahora acepta los 3 datos)
    private void mostrarAlerta(String titulo, String msg, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    @FXML
    private void volverAlLogin() {
        try {
            App.setRoot("login");
        } catch (java.io.IOException e) {
            System.out.println("Error al regresar: " + e.getMessage());
        }
    }
}