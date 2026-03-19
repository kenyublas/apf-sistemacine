package com.cine.view;

import com.cine.model.Usuario;

import javax.swing.*;
import java.awt.*;

public class EmpleadoDashboardView extends DashboardBase {
    private JButton btnGestionPeliculas;
    private JButton btnGestionFunciones;
    private JButton btnGestionReservas;
    private JButton btnCartelera;

    public EmpleadoDashboardView(Usuario usuario) {
        super(usuario, "Panel de Empleado");
        initializeContent();
    }

    @Override
    protected void initializeContent() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitulo = new JLabel("Panel de Empleado", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lblTitulo, gbc);

        // Botones con permisos limitados
        gbc.gridwidth = 1;
        gbc.gridy = 1;

        // Fila 1
        gbc.gridx = 0;
        btnGestionPeliculas = new JButton("Gestión de Películas");
        btnGestionPeliculas.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionPeliculas, gbc);

        gbc.gridx = 1;
        btnGestionFunciones = new JButton("Gestión de Funciones");
        btnGestionFunciones.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionFunciones, gbc);

        // Fila 2
        gbc.gridx = 0;
        gbc.gridy = 2;
        btnGestionReservas = new JButton("Gestión de Reservas");
        btnGestionReservas.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnGestionReservas, gbc);

        gbc.gridx = 1;
        btnCartelera = new JButton("Ver Cartelera");
        btnCartelera.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(btnCartelera, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    // Getters
    public JButton getBtnGestionPeliculas() { return btnGestionPeliculas; }
    public JButton getBtnGestionFunciones() { return btnGestionFunciones; }
    public JButton getBtnGestionReservas() { return btnGestionReservas; }
    public JButton getBtnCartelera() { return btnCartelera; }
}