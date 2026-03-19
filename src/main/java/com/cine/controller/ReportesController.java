package com.cine.controller;

import com.cine.service.ReportesService;
import com.cine.view.ReportesView;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Controlador para gestionar la lógica de reportes
 */
public class ReportesController {
    private ReportesView view;
    private ReportesService service;

    public ReportesController(ReportesView view, ReportesService service) {
        this.view = view;
        this.service = service;

        initializeController();
    }

    private void initializeController() {
        // Configurar listeners
        view.getCmbTipoReporte().addActionListener(new TipoReporteListener());
        view.getBtnGenerar().addActionListener(new GenerarReporteListener());
        view.getBtnExportar().addActionListener(new ExportarReporteListener());
        view.getBtnVolver().addActionListener(new VolverListener());

        // Inicializar panel de fechas
        view.actualizarPanelFechas((String) view.getCmbTipoReporte().getSelectedItem());
    }

    /**
     * Listener para cuando cambia el tipo de reporte
     */
    private class TipoReporteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String tipoReporte = (String) view.getCmbTipoReporte().getSelectedItem();
            view.actualizarPanelFechas(tipoReporte);
        }
    }

    /**
     * Listener para generar reporte
     */
    private class GenerarReporteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String tipoReporte = (String) view.getCmbTipoReporte().getSelectedItem();
                String resultado = generarReporte(tipoReporte);
                view.mostrarResultado(resultado);
            } catch (Exception ex) {
                view.mostrarError("Error al generar el reporte: " + ex.getMessage());
            }
        }
    }

    /**
     * Listener para exportar reporte
     */
    private class ExportarReporteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String contenido = view.getTxtResultado().getText();
                if (contenido.isEmpty()) {
                    view.mostrarError("No hay reporte para exportar. Genere un reporte primero.");
                    return;
                }

                String csv = service.exportarACSV(contenido);

                // Aquí podrías guardar en archivo, por ahora mostramos en un diálogo
                JTextArea textArea = new JTextArea(csv);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new java.awt.Dimension(600, 400));

                JOptionPane.showMessageDialog(view, scrollPane, "Reporte CSV", JOptionPane.INFORMATION_MESSAGE);

                view.mostrarMensaje("Reporte exportado exitosamente");
            } catch (Exception ex) {
                view.mostrarError("Error al exportar el reporte: " + ex.getMessage());
            }
        }
    }

    /**
     * Listener para volver al dashboard
     */
    private class VolverListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            view.dispose();
            // Aquí podrías volver a tu dashboard principal
        }
    }

    /**
     * Genera el reporte según el tipo seleccionado
     */
    private String generarReporte(String tipoReporte) {
        switch (tipoReporte) {
            case "Ventas por Período":
                return generarReporteVentas();

            case "Películas Más Populares":
                return generarReportePeliculasPopulares();

            case "Ocupación de Salas":
                return generarReporteOcupacionSalas();

            case "Clientes Más Activos":
                return service.generarReporteClientesActivos();

            case "Ingresos por Fecha":
                return generarReporteIngresos();

            default:
                return "Tipo de reporte no válido";
        }
    }

    /**
     * Genera reporte de ventas con fechas del panel
     */
    private String generarReporteVentas() {
        try {
            JPanel panelFechas = view.getPanelFechas();
            LocalDate fechaInicio = obtenerFechaDesdePanel(panelFechas, 1); // Primer campo de fecha
            LocalDate fechaFin = obtenerFechaDesdePanel(panelFechas, 3); // Segundo campo de fecha

            if (fechaInicio == null || fechaFin == null) {
                return "Error: Fechas no válidas";
            }

            if (fechaInicio.isAfter(fechaFin)) {
                return "Error: La fecha de inicio no puede ser posterior a la fecha fin";
            }

            return service.generarReporteVentas(fechaInicio, fechaFin);
        } catch (Exception e) {
            return "Error al generar reporte de ventas: " + e.getMessage();
        }
    }

    /**
     * Genera reporte de películas populares
     */
    private String generarReportePeliculasPopulares() {
        try {
            JPanel panelFechas = view.getPanelFechas();
            int mes = obtenerMesDesdePanel(panelFechas);
            int año = obtenerAñoDesdePanel(panelFechas);

            if (mes < 1 || mes > 12) {
                return "Error: Mes no válido";
            }

            if (año < 2000 || año > 2030) {
                return "Error: Año no válido";
            }

            return service.generarReportePeliculasPopulares(mes, año);
        } catch (Exception e) {
            return "Error al generar reporte de películas populares: " + e.getMessage();
        }
    }

    /**
     * Genera reporte de ocupación de salas
     */
    private String generarReporteOcupacionSalas() {
        try {
            JPanel panelFechas = view.getPanelFechas();
            int mes = obtenerMesDesdePanel(panelFechas);
            int año = obtenerAñoDesdePanel(panelFechas);

            if (mes < 1 || mes > 12) {
                return "Error: Mes no válido";
            }

            if (año < 2000 || año > 2030) {
                return "Error: Año no válido";
            }

            return service.generarReporteOcupacionSalas(mes, año);
        } catch (Exception e) {
            return "Error al generar reporte de ocupación: " + e.getMessage();
        }
    }

    /**
     * Genera reporte de ingresos (similar a ventas pero con diferente enfoque)
     */
    private String generarReporteIngresos() {
        // Por ahora usamos el mismo reporte de ventas
        return generarReporteVentas();
    }

    // ===== MÉTODOS AUXILIARES =====

    /**
     * Obtiene fecha desde los campos del panel
     */
    private LocalDate obtenerFechaDesdePanel(JPanel panel, int componentIndex) {
        try {
            if (panel.getComponentCount() > componentIndex) {
                JTextField txtFecha = (JTextField) panel.getComponent(componentIndex);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return LocalDate.parse(txtFecha.getText(), formatter);
            }
        } catch (DateTimeParseException e) {
            view.mostrarError("Formato de fecha inválido. Use dd/MM/yyyy");
        }
        return null;
    }

    /**
     * Obtiene mes desde el ComboBox del panel
     */
    private int obtenerMesDesdePanel(JPanel panel) {
        if (panel.getComponentCount() > 1) {
            JComboBox<String> cmbMes = (JComboBox<String>) panel.getComponent(1);
            return cmbMes.getSelectedIndex() + 1; // +1 porque los meses van de 1 a 12
        }
        return -1;
    }

    /**
     * Obtiene año desde el campo de texto del panel
     */
    private int obtenerAñoDesdePanel(JPanel panel) {
        try {
            if (panel.getComponentCount() > 3) {
                JTextField txtAnio = (JTextField) panel.getComponent(3);
                return Integer.parseInt(txtAnio.getText());
            }
        } catch (NumberFormatException e) {
            view.mostrarError("Año inválido");
        }
        return -1;
    }
}
