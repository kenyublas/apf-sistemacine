package com.cine.view;

import com.cine.model.Cliente;
import com.cine.model.Usuario;

import javax.swing.*;
import java.awt.*;

public class ClienteDashboardView extends JFrame {
    private JButton btnReservarEntradas;
    private JButton btnHistorialReservas;
    private JButton btnCerrarSesion;
    private Cliente cliente;

    public ClienteDashboardView(Usuario usuario, Cliente cliente) {
        this.cliente = cliente;
        initializeUI(usuario);
    }

    private void initializeUI(Usuario usuario) {
        setTitle("Cine System - Panel de Cliente");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        // Layout principal
        setLayout(new BorderLayout());

        // Header con información del cliente
        add(createHeaderPanel(usuario), BorderLayout.NORTH);

        // Panel principal con botones
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel(Usuario usuario) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Información del cliente
        JLabel userInfo = new JLabel(
                String.format("Bienvenido: %s | Cliente: %s",
                        usuario.getUsername(),
                        cliente.getNombreCompleto())
        );
        userInfo.setForeground(Color.WHITE);
        userInfo.setFont(new Font("Arial", Font.BOLD, 14));

        // Botón de cerrar sesión
        btnCerrarSesion = new JButton("Cerrar Sesión");

        headerPanel.add(userInfo, BorderLayout.WEST);
        headerPanel.add(btnCerrarSesion, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblTitulo = new JLabel("Panel de Cliente", JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(lblTitulo, gbc);

        // Botones
        gbc.gridwidth = 1;
        gbc.gridy = 1;

        gbc.gridx = 0;
        btnReservarEntradas = new JButton("Reservar Entradas");
        btnReservarEntradas.setFont(new Font("Arial", Font.PLAIN, 16));
        btnReservarEntradas.setPreferredSize(new Dimension(200, 60));
        mainPanel.add(btnReservarEntradas, gbc);

        gbc.gridx = 1;
        btnHistorialReservas = new JButton("Mi Historial de Reservas");
        btnHistorialReservas.setFont(new Font("Arial", Font.PLAIN, 16));
        btnHistorialReservas.setPreferredSize(new Dimension(200, 60));
        mainPanel.add(btnHistorialReservas, gbc);

        return mainPanel;
    }

    // Getters
    public JButton getBtnReservarEntradas() { return btnReservarEntradas; }
    public JButton getBtnHistorialReservas() { return btnHistorialReservas; }
    public JButton getBtnCerrarSesion() { return btnCerrarSesion; }
    public Cliente getCliente() { return cliente; }
}