package com.mycompany.museo_javafx.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySQLConnect {

    private Connection conn;
    private String host = "localhost";
    private String port = "3306";
    private String db = "museoFinal";
    private String username = "root";
    private String password = "mandala1406S.";

    private static MySQLConnect instance;

    public MySQLConnect() {
        String driver = "com.mysql.cj.jdbc.Driver";
        String url = "jdbc:mysql://" + host + ":" + port + "/" + db
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        try {
            Class.forName(driver);
            conn = DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        instance = this;
    }

    public Connection connection() {
        return conn;
    }

    // Este es el método que usará el LoginController
    public static Connection getConnection() {
        if (instance == null || isConnectionClosed()) {
            instance = new MySQLConnect();
        }
        return instance.connection();
    }

    private static boolean isConnectionClosed() {
        try {
            return instance.conn == null || instance.conn.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    public void close() {
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Agrega estos métodos a MySQLConnect para que el controlador funcione
public List<String[]> cargarUsuariosDesdeBD() throws SQLException {
    List<String[]> lista = new ArrayList<>();
    String query = "SELECT * FROM usuarios";
    try (Statement st = connection().createStatement(); ResultSet rs = st.executeQuery(query)) {
        while (rs.next()) {
            lista.add(new String[]{
                String.valueOf(rs.getInt("id")),
                rs.getString("nombre"),
                rs.getString("contraseña"),
                rs.getString("rol")
            });
        }
    }
    return lista;
}

public boolean createUser(int id, String rol, String nombre, String pass) {
    String sql = "INSERT INTO usuarios (id, nombre, contraseña, rol) VALUES (?, ?, ?, ?)";
    try (java.sql.PreparedStatement ps = connection().prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.setString(3, pass);
        ps.setString(4, rol);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

public boolean removeUser(int id, String rol, String nombre, String pass) {
    String sql = "INSERT INTO usuarios (id, nombre, contraseña, rol) VALUES (?, ?, ?, ?)";
    try (java.sql.PreparedStatement ps = connection().prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.setString(3, pass);
        ps.setString(4, rol);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
public boolean setUser(int id, String rol, String nombre, String pass) {
    String sql = "INSERT INTO usuarios (id, nombre, contraseña, rol) VALUES (?, ?, ?, ?)";
    try (java.sql.PreparedStatement ps = connection().prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.setString(3, pass);
        ps.setString(4, rol);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

public boolean setUserPassword(int id, String rol, String nombre, String pass) {
    String sql = "INSERT INTO usuarios (id, nombre, contraseña, rol) VALUES (?, ?, ?, ?)";
    try (java.sql.PreparedStatement ps = connection().prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.setString(3, pass);
        ps.setString(4, rol);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

}