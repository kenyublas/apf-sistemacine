package com.cine.service;

import java.time.LocalDate;
import java.util.*;

/**
 * Servicio para generar reportes del sistema
 */
public class ReportesService {

    public ReportesService() {
        // Inicializar servicios necesarios
    }

    /**
     * Genera un reporte de ventas por período
     */
    public String generarReporteVentas(LocalDate fechaInicio, LocalDate fechaFin) {
        StringBuilder reporte = new StringBuilder();

        reporte.append("=== REPORTE DE VENTAS ===\n\n");
        reporte.append("Período: ").append(fechaInicio).append(" a ").append(fechaFin).append("\n");
        reporte.append("==========================================\n\n");

        // Datos de ejemplo - en un sistema real esto vendría de la base de datos
        reporte.append("VENTAS POR PELÍCULA:\n");
        reporte.append("-------------------\n");
        reporte.append(String.format("%-25s %-8s %-10s\n", "Película", "Entradas", "Total"));
        reporte.append(String.format("%-25s %-8s %-10s\n", "-----------------------", "--------", "----------"));
        reporte.append(String.format("%-25s %-8d $%-9.2f\n", "Avengers: Endgame", 45, 5400.00));
        reporte.append(String.format("%-25s %-8d $%-9.2f\n", "John Wick 4", 32, 3840.00));
        reporte.append(String.format("%-25s %-8d $%-9.2f\n", "Toy Story 4", 28, 2240.00));
        reporte.append(String.format("%-25s %-8d $%-9.2f\n", "Dune (Parte Uno)", 25, 3000.00));

        reporte.append("\nVENTAS POR DÍA:\n");
        reporte.append("-------------\n");
        reporte.append(String.format("%-12s %-8s %-10s\n", "Fecha", "Entradas", "Total"));
        reporte.append(String.format("%-12s %-8s %-10s\n", "------------", "--------", "----------"));
        reporte.append(String.format("%-12s %-8d $%-9.2f\n", "2024-01-15", 25, 3000.00));
        reporte.append(String.format("%-12s %-8d $%-9.2f\n", "2024-01-16", 18, 2160.00));
        reporte.append(String.format("%-12s %-8d $%-9.2f\n", "2024-01-17", 32, 3840.00));
        reporte.append(String.format("%-12s %-8d $%-9.2f\n", "2024-01-18", 22, 2640.00));

        reporte.append("\nRESUMEN:\n");
        reporte.append("-------\n");
        reporte.append(String.format("Total de entradas vendidas: %d\n", 130));
        reporte.append(String.format("Ingresos totales: $%.2f\n", 14480.00));
        reporte.append(String.format("Promedio por entrada: $%.2f\n", 111.38));
        reporte.append(String.format("Día con más ventas: 2024-01-17 (32 entradas)\n"));

        return reporte.toString();
    }

    /**
     * Genera un reporte de películas más populares
     */
    public String generarReportePeliculasPopulares(int mes, int año) {
        StringBuilder reporte = new StringBuilder();

        reporte.append("=== PELÍCULAS MÁS POPULARES ===\n\n");
        reporte.append("Mes: ").append(mes).append("/").append(año).append("\n");
        reporte.append("================================\n\n");

        reporte.append(String.format("%-3s %-25s %-10s %-12s %-10s\n",
                "Pos", "Película", "Género", "Entradas", "Ingresos"));
        reporte.append(String.format("%-3s %-25s %-10s %-12s %-10s\n",
                "---", "-------------------------", "----------", "------------", "----------"));

        // Datos de ejemplo
        String[][] peliculas = {
                {"1", "Avengers: Endgame", "Acción", "45", "$5,400.00"},
                {"2", "John Wick 4", "Acción", "32", "$3,840.00"},
                {"3", "Dune (Parte Uno)", "Ciencia Ficción", "25", "$3,000.00"},
                {"4", "Toy Story 4", "Animación", "28", "$2,240.00"},
                {"5", "Interstellar", "Ciencia Ficción", "18", "$2,160.00"}
        };

        for (String[] pelicula : peliculas) {
            reporte.append(String.format("%-3s %-25s %-10s %-12s %-10s\n",
                    pelicula[0], pelicula[1], pelicula[2], pelicula[3], pelicula[4]));
        }

        reporte.append("\nESTADÍSTICAS POR GÉNERO:\n");
        reporte.append("-----------------------\n");
        reporte.append(String.format("%-15s %-8s %-10s\n", "Género", "Entradas", "Ingresos"));
        reporte.append(String.format("%-15s %-8s %-10s\n", "---------------", "--------", "----------"));
        reporte.append(String.format("%-15s %-8d $%-9.2f\n", "Acción", 77, 9240.00));
        reporte.append(String.format("%-15s %-8d $%-9.2f\n", "Ciencia Ficción", 43, 5160.00));
        reporte.append(String.format("%-15s %-8d $%-9.2f\n", "Animación", 28, 2240.00));

        return reporte.toString();
    }

    /**
     * Genera un reporte de ocupación de salas
     */
    public String generarReporteOcupacionSalas(int mes, int año) {
        StringBuilder reporte = new StringBuilder();

        reporte.append("=== OCUPACIÓN DE SALAS ===\n\n");
        reporte.append("Mes: ").append(mes).append("/").append(año).append("\n");
        reporte.append("==========================\n\n");

        reporte.append(String.format("%-15s %-8s %-8s %-10s %-12s\n",
                "Sala", "Capacidad", "Ocupadas", "Ocupación", "Ingresos"));
        reporte.append(String.format("%-15s %-8s %-8s %-10s %-12s\n",
                "---------------", "--------", "--------", "----------", "------------"));

        // Datos de ejemplo
        String[][] salas = {
                {"Sala 1 - Premium", "100", "85", "85.0%", "$10,200.00"},
                {"Sala 2 - 3D", "80", "72", "90.0%", "$8,640.00"},
                {"Sala 3 - Standard", "120", "95", "79.2%", "$9,500.00"},
                {"Sala 4 - VIP", "50", "42", "84.0%", "$8,400.00"}
        };

        for (String[] sala : salas) {
            reporte.append(String.format("%-15s %-8s %-8s %-10s %-12s\n",
                    sala[0], sala[1], sala[2], sala[3], sala[4]));
        }

        reporte.append("\nRESUMEN:\n");
        reporte.append("-------\n");
        reporte.append(String.format("Capacidad total: %d asientos\n", 350));
        reporte.append(String.format("Ocupación total: %d asientos\n", 294));
        reporte.append(String.format("Ocupación promedio: %.1f%%\n", 84.0));
        reporte.append(String.format("Ingresos totales: $%.2f\n", 36740.00));
        reporte.append(String.format("Sala más ocupada: Sala 2 - 3D (90.0%%)\n"));

        return reporte.toString();
    }

    /**
     * Genera un reporte de clientes más activos
     */
    public String generarReporteClientesActivos() {
        StringBuilder reporte = new StringBuilder();

        reporte.append("=== CLIENTES MÁS ACTIVOS ===\n\n");
        reporte.append("================================\n\n");

        reporte.append(String.format("%-3s %-20s %-12s %-10s %-15s\n",
                "Pos", "Cliente", "Reservas", "Entradas", "Total Gastado"));
        reporte.append(String.format("%-3s %-20s %-12s %-10s %-15s\n",
                "---", "--------------------", "------------", "----------", "---------------"));

        // Datos de ejemplo
        String[][] clientes = {
                {"1", "Juan Pérez", "8", "12", "$1,440.00"},
                {"2", "María García", "6", "10", "$1,200.00"},
                {"3", "Carlos López", "5", "8", "$960.00"},
                {"4", "Ana Martínez", "4", "6", "$720.00"},
                {"5", "Pedro Rodríguez", "3", "5", "$600.00"}
        };

        for (String[] cliente : clientes) {
            reporte.append(String.format("%-3s %-20s %-12s %-10s %-15s\n",
                    cliente[0], cliente[1], cliente[2], cliente[3], cliente[4]));
        }

        reporte.append("\nESTADÍSTICAS:\n");
        reporte.append("------------\n");
        reporte.append(String.format("Total de clientes activos: %d\n", 5));
        reporte.append(String.format("Reservas totales: %d\n", 26));
        reporte.append(String.format("Entradas totales: %d\n", 41));
        reporte.append(String.format("Ingresos de clientes frecuentes: $%.2f\n", 4920.00));

        return reporte.toString();
    }

    /**
     * Exporta un reporte a formato CSV
     */
    public String exportarACSV(String reporte) {
        // Por ahora solo retornamos el mismo texto
        // En una implementación real, esto formatearía como CSV
        return reporte.replace(" ", ",").replace("$", "").replace("%", "");
    }


}
