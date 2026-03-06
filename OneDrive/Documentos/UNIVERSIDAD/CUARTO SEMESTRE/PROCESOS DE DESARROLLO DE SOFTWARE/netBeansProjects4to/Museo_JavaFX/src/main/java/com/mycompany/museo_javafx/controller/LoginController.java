package com.mycompany.museo_javafx.controller;

import com.mycompany.museo_javafx.App;
import com.mycompany.museo_javafx.util.MySQLConnect;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;

    @FXML
    private void handleLogin() {
        String user = txtUsuario.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            mostrarAlerta("Campos vacíos", "Por favor, llena todos los campos.", Alert.AlertType.WARNING);
            return;
        }

        try {
            Connection con = MySQLConnect.getConnection(); 
            if (con != null) {
                // Ajustado a 'contraseña' para que coincida con tu AdminUserEditController2
                String sql = "SELECT * FROM usuarios WHERE nombre = ? AND contraseña = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, user);
                ps.setString(2, pass);
                
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    // Si el login es correcto, vamos a la pantalla principal
                    irAArtistas();
                } else {
                    mostrarAlerta("Error", "Usuario o contraseña incorrectos", Alert.AlertType.ERROR);
                }
            }
        } catch (SQLException e) {
            mostrarAlerta("Error de DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void irAArtistas() {
        try {
            App.setRoot("artistas"); 
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la vista de artistas", Alert.AlertType.ERROR);
        }
    }

@FXML
private void abrirRegistroUsuarios() {
    try {
        // App.setRoot añade automáticamente el ".fxml" 
        // y busca en el paquete com.mycompany.museo_javafx
        App.setRoot("AdminUserEditController"); 
    } catch (IOException e) {
        mostrarAlerta("Error", "Archivo no encontrado: AdminUserEditController.fxml", Alert.AlertType.ERROR);
        e.printStackTrace();
    }
}

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}