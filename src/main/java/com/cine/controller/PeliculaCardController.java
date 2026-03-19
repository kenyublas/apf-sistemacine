package com.cine.controller;

import com.cine.model.Pelicula;
import com.cine.service.PeliculaService;
import com.cine.view.PeliculaCardView;
import com.cine.view.PeliculaView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PeliculaCardController {
    private PeliculaCardView view;
    private PeliculaService service;
    private List<Pelicula> todasLasPeliculas;

    public PeliculaCardController(PeliculaCardView view, PeliculaService service) {
        this.view = view;
        this.service = service;

        cargarTodasLasPeliculas();
        setupEventListeners();
        view.setVisible(true);
    }

    private void cargarTodasLasPeliculas() {
        todasLasPeliculas = service.obtenerTodasLasPeliculas();
        view.actualizarCartelera(todasLasPeliculas);

        añadirListenersDetalles(todasLasPeliculas);
    }

    private void setupEventListeners() {
        // Botón Volver
        view.getBtnVolver().addActionListener(e -> view.dispose());

        // Botón Agregar
        view.getBtnAgregar().addActionListener(e -> abrirGestionPeliculas());

        // Botón Filtrar
        view.getBtnFiltrar().addActionListener(e -> filtrarPeliculas());
    }

    private void filtrarPeliculas() {
        String generoSeleccionado = (String) view.getCmbFiltroGenero().getSelectedItem();

        if ("Todos".equals(generoSeleccionado)) {
            view.actualizarCartelera(todasLasPeliculas);
            añadirListenersDetalles(todasLasPeliculas);
        } else {
            List<Pelicula> peliculasFiltradas = todasLasPeliculas.stream()
                    .filter(p -> generoSeleccionado.equals(p.getGenero()))
                    .toList();
            view.actualizarCartelera(peliculasFiltradas);
            añadirListenersDetalles(peliculasFiltradas);
        }
    }

    private void añadirListenersDetalles(List<Pelicula> peliculas) {
        Component[] components = view.getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                JViewport viewport = scrollPane.getViewport();
                añadirListenersRecursivo(viewport.getView(), peliculas);
            }
        }
    }

    private void añadirListenersRecursivo(Component comp, List<Pelicula> peliculas) {
        if (comp instanceof JPanel) {
            JPanel panel = (JPanel) comp;
            for (Component child : panel.getComponents()) {
                if (child instanceof JButton) {
                    JButton btn = (JButton) child;
                    if ("Ver Detalles".equals(btn.getText())) {
                        // Remover listeners existentes
                        for (ActionListener al : btn.getActionListeners()) {
                            btn.removeActionListener(al);
                        }
                        // Añadir nuevo listener
                        btn.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                for (Pelicula pelicula : peliculas) {
                                    if (btn.getClientProperty("peliculaId") != null &&
                                            btn.getClientProperty("peliculaId").equals(pelicula.getId())) {
                                        view.mostrarDetallesPelicula(pelicula);
                                        break;
                                    }
                                }
                            }
                        });
                    }
                } else if (child instanceof Container) {
                    añadirListenersRecursivo(child, peliculas);
                }
            }
        }
    }

    private void abrirGestionPeliculas() {
        PeliculaView peliculaView = new PeliculaView();
        PeliculaController peliculaController = new PeliculaController(peliculaView, service);
    }
}