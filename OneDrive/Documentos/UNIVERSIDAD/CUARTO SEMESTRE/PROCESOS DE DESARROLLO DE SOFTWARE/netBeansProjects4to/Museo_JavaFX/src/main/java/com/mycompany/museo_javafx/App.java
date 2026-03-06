package com.mycompany.museo_javafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    
public void start(Stage stage) throws IOException {
    // 1. Creamos la escena y la guardamos en la variable 'scene'
     scene = new Scene(loadFXML("login"), 640, 480);
    
    // 2. Le cargamos el archivo de estilos (Ruta corregida)
    scene.getStylesheets().add(getClass().getResource("/com/mycompany/museo_javafx/css/estilos.css").toExternalForm());
    
    // 3. Mostramos la ventana
    stage.setScene(scene);
    stage.show();
}

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
    // Intento 1: Buscar en el mismo paquete que la clase App
    java.net.URL resource = App.class.getResource(fxml + ".fxml");
    
    // Intento 2: Si no lo halla, buscar con la ruta absoluta
    if (resource == null) {
        resource = App.class.getResource("/com/mycompany/museo_javafx/" + fxml + ".fxml");
    }

    if (resource == null) {
        throw new IOException("No se pudo encontrar el archivo: " + fxml + ".fxml en ninguna ubicación conocida.");
    }

    FXMLLoader fxmlLoader = new FXMLLoader(resource);
    return fxmlLoader.load();
}

    public static void main(String[] args) {
        launch();
    }
}