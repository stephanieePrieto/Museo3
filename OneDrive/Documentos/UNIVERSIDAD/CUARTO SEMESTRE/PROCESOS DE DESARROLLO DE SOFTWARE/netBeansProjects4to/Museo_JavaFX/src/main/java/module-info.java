module com.mycompany.museo_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    // java.base se requiere automáticamente, no es necesario declararlo, pero no estorba.

    // 1. Permite que JavaFX acceda a tus FXML y Controladores
    opens com.mycompany.museo_javafx.controller to javafx.fxml;
    
    // 2. Permite que JavaFX acceda a tus clases de modelo si usas TableViews
    opens com.mycompany.museo_javafx.models to javafx.base;

    // 3. Exporta el paquete principal donde está App.java
    exports com.mycompany.museo_javafx;
    
    // 4. Exporta los demás paquetes si otras partes del proyecto necesitan verlos
    exports com.mycompany.museo_javafx.controller;
    exports com.mycompany.museo_javafx.models;
}