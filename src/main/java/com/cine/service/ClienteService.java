package com.cine.service;

import com.cine.dao.ClienteDAO;
import com.cine.model.Cliente;
import com.cine.model.Usuario;

import java.time.LocalDate;
import java.util.*;

/**
 * Servicio para la lógica de negocio de clientes.
 * Maneja operaciones relacionadas con clientes.
 */
public class ClienteService {
    private ClienteDAO clienteDAO;

    public ClienteService() {
        this.clienteDAO = new ClienteDAO();
    }

    // ===== MÉTODOS BÁSICOS DE CONSULTA =====

    /**
     * Obtiene un cliente específico por su ID
     * @param id ID del cliente a buscar
     * @return Cliente encontrado o null si no existe
     */
    public Cliente obtenerClientePorId(int id) {
        return clienteDAO.obtenerPorId(id);
    }

    /**
     * Obtiene un cliente por el ID de usuario asociado
     * @param usuarioId ID del usuario
     * @return Cliente encontrado o null si no existe
     */
    public Cliente obtenerClientePorUsuarioId(int usuarioId) {
        return clienteDAO.obtenerPorUsuarioId(usuarioId);
    }

    /**
     * Obtiene todos los clientes del sistema para administración
     * @return Lista de todos los clientes
     */
    public List<Cliente> obtenerTodosLosClientes() {
        return clienteDAO.obtenerTodos();
    }

    // ===== MÉTODOS DE CREACIÓN Y ACTUALIZACIÓN =====

    /**
     * Crea un nuevo cliente a partir de un usuario existente
     * @param usuario Usuario base para el cliente
     * @param nombreCompleto Nombre completo del cliente
     * @param email Email del cliente (opcional)
     * @param telefono Teléfono del cliente (opcional)
     * @return Cliente creado o null si hubo error
     */
    public Cliente crearClienteDesdeUsuario(Usuario usuario, String nombreCompleto, String email, String telefono) {
        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setNombreCompleto(nombreCompleto != null ? nombreCompleto : usuario.getUsername());
        cliente.setEmail(email);
        cliente.setTelefono(telefono);
        cliente.setFechaRegistro(LocalDate.now());

        if (clienteDAO.insertar(cliente)) {
            return cliente;
        }
        return null;
    }

    /**
     * Actualiza la información de un cliente existente
     * @param cliente Cliente con los datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizarCliente(Cliente cliente) {
        if (validarCliente(cliente)) {
            return clienteDAO.actualizar(cliente);
        }
        return false;
    }

    // ===== MÉTODOS DE BÚSQUEDA Y FILTRADO =====

    /**
     * Busca clientes por nombre (búsqueda parcial)
     * @param nombre Texto a buscar en los nombres
     * @return Lista de clientes que coinciden con la búsqueda
     */
    public List<Cliente> buscarClientesPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return obtenerTodosLosClientes();
        }
        return clienteDAO.buscarPorNombre(nombre.trim());
    }

    /**
     * Obtiene clientes registrados en una fecha específica
     * @param fecha Fecha de registro a filtrar
     * @return Lista de clientes registrados en esa fecha
     */
    public List<Cliente> obtenerClientesPorFechaRegistro(LocalDate fecha) {
        List<Cliente> todos = obtenerTodosLosClientes();
        return todos.stream()
                .filter(c -> c.getFechaRegistro().equals(fecha))
                .toList();
    }

    /**
     * Obtiene clientes registrados en un rango de fechas
     * @param fechaInicio Fecha de inicio del rango
     * @param fechaFin Fecha de fin del rango
     * @return Lista de clientes registrados en el rango
     */
    public List<Cliente> obtenerClientesPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Cliente> todos = obtenerTodosLosClientes();
        return todos.stream()
                .filter(c -> !c.getFechaRegistro().isBefore(fechaInicio) && !c.getFechaRegistro().isAfter(fechaFin))
                .toList();
    }

    /**
     * Obtiene clientes que tienen email registrado
     * @return Lista de clientes con email
     */
    public List<Cliente> obtenerClientesConEmail() {
        List<Cliente> todos = obtenerTodosLosClientes();
        return todos.stream()
                .filter(c -> c.getEmail() != null && !c.getEmail().isEmpty())
                .toList();
    }

    /**
     * Obtiene clientes que tienen teléfono registrado
     * @return Lista de clientes con teléfono
     */
    public List<Cliente> obtenerClientesConTelefono() {
        List<Cliente> todos = obtenerTodosLosClientes();
        return todos.stream()
                .filter(c -> c.getTelefono() != null && !c.getTelefono().isEmpty())
                .toList();
    }

    // ===== MÉTODOS DE ESTADÍSTICAS Y REPORTES =====

    /**
     * Obtiene estadísticas generales de clientes
     * @return Mapa con las estadísticas de clientes
     */
    public Map<String, Object> obtenerEstadisticasClientes() {
        List<Cliente> clientes = obtenerTodosLosClientes();
        Map<String, Object> stats = new HashMap<>();

        // Estadísticas básicas
        stats.put("totalClientes", clientes.size());

        long clientesConEmail = clientes.stream()
                .filter(c -> c.getEmail() != null && !c.getEmail().isEmpty())
                .count();
        stats.put("clientesConEmail", clientesConEmail);

        long clientesConTelefono = clientes.stream()
                .filter(c -> c.getTelefono() != null && !c.getTelefono().isEmpty())
                .count();
        stats.put("clientesConTelefono", clientesConTelefono);

        // Cliente más reciente
        Optional<Cliente> masReciente = clientes.stream()
                .max(Comparator.comparing(Cliente::getFechaRegistro));
        masReciente.ifPresent(cliente -> {
            stats.put("clienteMasReciente", cliente.getNombreCompleto());
            stats.put("fechaClienteMasReciente", cliente.getFechaRegistro());
        });

        // Cliente más antiguo
        Optional<Cliente> masAntiguo = clientes.stream()
                .min(Comparator.comparing(Cliente::getFechaRegistro));
        masAntiguo.ifPresent(cliente -> {
            stats.put("clienteMasAntiguo", cliente.getNombreCompleto());
            stats.put("fechaClienteMasAntiguo", cliente.getFechaRegistro());
        });

        // Porcentajes
        if (!clientes.isEmpty()) {
            double porcentajeConEmail = (double) clientesConEmail / clientes.size() * 100;
            double porcentajeConTelefono = (double) clientesConTelefono / clientes.size() * 100;

            stats.put("porcentajeConEmail", String.format("%.1f%%", porcentajeConEmail));
            stats.put("porcentajeConTelefono", String.format("%.1f%%", porcentajeConTelefono));
        }

        return stats;
    }

    /**
     * Obtiene el crecimiento de clientes por mes
     * @return Mapa con el número de clientes por mes
     */
    public Map<String, Long> obtenerCrecimientoMensual() {
        List<Cliente> clientes = obtenerTodosLosClientes();
        Map<String, Long> crecimiento = new TreeMap<>();

        for (Cliente cliente : clientes) {
            String mesAnio = cliente.getFechaRegistro().getMonth().toString() + " " +
                    cliente.getFechaRegistro().getYear();
            crecimiento.put(mesAnio, crecimiento.getOrDefault(mesAnio, 0L) + 1);
        }

        return crecimiento;
    }

    /**
     * Obtiene el top de clientes con más reservas (para futuras implementaciones)
     * @param limite Número máximo de clientes a retornar
     * @return Lista de clientes ordenados por número de reservas
     */
    public List<Map<String, Object>> obtenerTopClientes(int limite) {
        // Por ahora retornamos una lista vacía, esto se conectaría con el servicio de reservas
        // En una implementación real, esto consultaría la base de datos para contar reservas por cliente
        List<Map<String, Object>> topClientes = new ArrayList<>();

        // Datos de ejemplo
        List<Cliente> todosClientes = obtenerTodosLosClientes();
        for (int i = 0; i < Math.min(limite, todosClientes.size()); i++) {
            Cliente cliente = todosClientes.get(i);
            Map<String, Object> infoCliente = new HashMap<>();
            infoCliente.put("cliente", cliente.getNombreCompleto());
            infoCliente.put("totalReservas", new Random().nextInt(10) + 1); // Ejemplo aleatorio
            infoCliente.put("totalGastado", new Random().nextInt(1000) + 100); // Ejemplo aleatorio
            topClientes.add(infoCliente);
        }

        // Ordenar por número de reservas (descendente)
        topClientes.sort((a, b) -> ((Integer) b.get("totalReservas")).compareTo((Integer) a.get("totalReservas")));

        return topClientes;
    }

    // ===== MÉTODOS DE VALIDACIÓN =====

    /**
     * Valida los datos de un cliente antes de guardarlo
     * @param cliente Cliente a validar
     * @return true si el cliente es válido, false en caso contrario
     */
    private boolean validarCliente(Cliente cliente) {
        // Validar nombre completo
        if (cliente.getNombreCompleto() == null || cliente.getNombreCompleto().trim().isEmpty()) {
            return false;
        }

        if (cliente.getNombreCompleto().length() > 100) {
            return false;
        }

        // Validar email si está presente
        if (cliente.getEmail() != null && !cliente.getEmail().isEmpty()) {
            if (!cliente.getEmail().contains("@") || cliente.getEmail().length() > 100) {
                return false;
            }
        }

        // Validar teléfono si está presente
        if (cliente.getTelefono() != null && !cliente.getTelefono().isEmpty()) {
            if (cliente.getTelefono().length() > 20) {
                return false;
            }
        }

        // Validar que tenga usuario asociado
        if (cliente.getUsuario() == null) {
            return false;
        }

        return true;
    }

    /**
     * Verifica si un email ya está en uso por otro cliente
     * @param email Email a verificar
     * @param clienteIdExcluir ID del cliente a excluir (para ediciones)
     * @return true si el email ya está en uso, false si está disponible
     */
    public boolean emailEnUso(String email, Integer clienteIdExcluir) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        List<Cliente> clientes = obtenerTodosLosClientes();
        return clientes.stream()
                .filter(c -> clienteIdExcluir == null || c.getId() != clienteIdExcluir)
                .anyMatch(c -> email.equalsIgnoreCase(c.getEmail()));
    }

    // ===== MÉTODOS DE UTILIDAD =====

    /**
     * Obtiene el número total de clientes registrados
     * @return Número total de clientes
     */
    public int obtenerTotalClientes() {
        return obtenerTodosLosClientes().size();
    }

    /**
     * Obtiene clientes registrados hoy
     * @return Lista de clientes registrados hoy
     */
    public List<Cliente> obtenerClientesDeHoy() {
        return obtenerClientesPorFechaRegistro(LocalDate.now());
    }

    /**
     * Obtiene clientes registrados en los últimos 7 días
     * @return Lista de clientes registrados recientemente
     */
    public List<Cliente> obtenerClientesRecientes() {
        LocalDate hace7Dias = LocalDate.now().minusDays(7);
        List<Cliente> todos = obtenerTodosLosClientes();

        return todos.stream()
                .filter(c -> !c.getFechaRegistro().isBefore(hace7Dias))
                .toList();
    }

    /**
     * Genera un reporte resumido de clientes
     * @return String con el reporte formateado
     */
    public String generarReporteClientes() {
        Map<String, Object> stats = obtenerEstadisticasClientes();
        StringBuilder reporte = new StringBuilder();

        reporte.append("=== REPORTE DE CLIENTES ===\n\n");
        reporte.append("Total de clientes: ").append(stats.get("totalClientes")).append("\n");
        reporte.append("Clientes con email: ").append(stats.get("clientesConEmail")).append("\n");
        reporte.append("Clientes con teléfono: ").append(stats.get("clientesConTelefono")).append("\n");

        if (stats.containsKey("porcentajeConEmail")) {
            reporte.append("Porcentaje con email: ").append(stats.get("porcentajeConEmail")).append("\n");
        }

        if (stats.containsKey("clienteMasReciente")) {
            reporte.append("Cliente más reciente: ").append(stats.get("clienteMasReciente")).append("\n");
        }

        reporte.append("\nClientes registrados hoy: ").append(obtenerClientesDeHoy().size()).append("\n");
        reporte.append("Clientes registrados esta semana: ").append(obtenerClientesRecientes().size()).append("\n");

        return reporte.toString();
    }
}