package com.cine.controller;

import com.cine.model.Cliente;
import com.cine.service.ReservaService;
import com.cine.view.ClienteDashboardView;
import com.cine.view.HistorialReservasView;
import com.cine.view.ReservaView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ClienteDashboardController {
    private ClienteDashboardView view;
    private Cliente cliente;

    public ClienteDashboardController(ClienteDashboardView view, Cliente cliente) {
        this.view = view;
        this.cliente = cliente;

        setupEventListeners();
        view.setVisible(true);
    }

    private void setupEventListeners() {
        // Botón Reservar Entradas
        view.getBtnReservarEntradas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reservarEntradas();
            }
        });

        // Botón Historial de Reservas
        view.getBtnHistorialReservas().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                verHistorialReservas();
            }
        });

        // Botón Cerrar Sesión
        view.getBtnCerrarSesion().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
    }

    private void reservarEntradas() {
        ReservaView reservaView = new ReservaView();
        ReservaService reservaService = new ReservaService();
        new ReservaController(reservaView, reservaService, cliente);
    }

    private void verHistorialReservas() {
        HistorialReservasView historialView = new HistorialReservasView();
        ReservaService reservaService = new ReservaService();
        new HistorialReservasController(historialView, reservaService, cliente);
    }

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "¿Está seguro de que desea cerrar sesión?",
                "Confirmar cierre de sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            view.dispose();
            // Volver al login
            new com.cine.controller.LoginController(
                    new com.cine.view.LoginView(),
                    new com.cine.service.AuthService()
            );
        }
    }
}