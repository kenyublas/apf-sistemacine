package com.cine.view;

import com.cine.dao.DatabaseConnection;

public class Main {
    public static void main(String[] args) {
        // Prueba de conexión
        DatabaseConnection.testConnection();

        // Mostrar la ventana principal de login
        new LoginView().setVisible(true);
    }
}