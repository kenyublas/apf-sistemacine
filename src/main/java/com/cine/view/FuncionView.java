package com.cine.view;

import com.cine.model.Funcion;
import com.cine.model.Pelicula;
import com.cine.model.Sala;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vista para la gestión de funciones (CRUD).
 */
public class FuncionView extends JFrame {
    private JTable tablaFunciones;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JComboBox<String> cmbFiltroFecha;

    public FuncionView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Funciones de Cine");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAgregar = new JButton("Agregar Función");
        btnActualizar = new JButton("Actualizar Lista");

        topPanel.add(btnAgregar);
        topPanel.add(btnActualizar);
        topPanel.add(Box.createHorizontalStrut(20));

        topPanel.add(new JLabel("Filtrar por fecha:"));
        cmbFiltroFecha = new JComboBox<>(new String[]{"Todas", "Hoy", "Mañana", "Esta semana", "Próximas"});
        topPanel.add(cmbFiltroFecha);

        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        String[] columnNames = {"ID", "Película", "Sala", "Fecha", "Hora", "Precio", "Asientos Disp."};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaFunciones = new JTable(modeloTabla);
        tablaFunciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaFunciones);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnEditar = new JButton("Editar Función");
        btnEliminar = new JButton("Eliminar Función");
        btnVolver = new JButton("Volver al Dashboard");
        bottomPanel.add(btnEditar);
        bottomPanel.add(btnEliminar);
        bottomPanel.add(btnVolver);
        return bottomPanel;
    }

    public void actualizarTablaFunciones(List<Funcion> funciones) {
        modeloTabla.setRowCount(0);
        for (Funcion funcion : funciones) {
            Object[] rowData = {
                    funcion.getId(),
                    funcion.getPelicula().getTitulo(),
                    funcion.getSala().getNombre(),
                    funcion.getFechaFormateada(),
                    funcion.getHoraFormateada(),
                    funcion.getPrecioFormateado(),
                    funcion.getAsientosDisponibles() + "/" + funcion.getSala().getCapacidad()
            };
            modeloTabla.addRow(rowData);
        }
    }

    public Funcion mostrarFormularioFuncion(Funcion funcion, List<Pelicula> peliculas, List<Sala> salas) {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

        // Combo para películas
        JComboBox<Pelicula> cmbPelicula = new JComboBox<>();
        for (Pelicula pelicula : peliculas) {
            cmbPelicula.addItem(pelicula);
        }
        cmbPelicula.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pelicula) {
                    setText(((Pelicula) value).getTitulo());
                }
                return this;
            }
        });

        // Combo para salas
        JComboBox<Sala> cmbSala = new JComboBox<>();
        for (Sala sala : salas) {
            cmbSala.addItem(sala);
        }
        cmbSala.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Sala) {
                    setText(((Sala) value).getInfoCompleta());
                }
                return this;
            }
        });

        // Campo para fecha y hora
        JTextField txtFecha = new JTextField(20);
        JTextField txtHora = new JTextField(20);

        // Campo para precio
        JTextField txtPrecio = new JTextField(20);

        // Si se está editando, llenar los campos
        if (funcion != null) {
            cmbPelicula.setSelectedItem(funcion.getPelicula());
            cmbSala.setSelectedItem(funcion.getSala());
            txtFecha.setText(funcion.getFechaFormateada());
            txtHora.setText(funcion.getHoraFormateada());
            txtPrecio.setText(String.valueOf(funcion.getPrecio()));
        } else {
            // Valores por defecto
            txtFecha.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            txtHora.setText("18:00");
            txtPrecio.setText("50.00");
        }

        panel.add(new JLabel("Película:"));
        panel.add(cmbPelicula);
        panel.add(new JLabel("Sala:"));
        panel.add(cmbSala);
        panel.add(new JLabel("Fecha (dd/MM/yyyy):"));
        panel.add(txtFecha);
        panel.add(new JLabel("Hora (HH:mm):"));
        panel.add(txtHora);
        panel.add(new JLabel("Precio:"));
        panel.add(txtPrecio);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                funcion == null ? "Agregar Función" : "Editar Función",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            // Validaciones
            if (txtFecha.getText().trim().isEmpty() || txtHora.getText().trim().isEmpty() ||
                    txtPrecio.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Todos los campos son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            try {
                // Parsear fecha y hora
                String fechaHoraStr = txtFecha.getText().trim() + " " + txtHora.getText().trim();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                LocalDateTime fechaHora = LocalDateTime.parse(fechaHoraStr, formatter);

                // Parsear precio
                double precio = Double.parseDouble(txtPrecio.getText().trim());

                // Crear la función
                Pelicula peliculaSeleccionada = (Pelicula) cmbPelicula.getSelectedItem();
                Sala salaSeleccionada = (Sala) cmbSala.getSelectedItem();

                Funcion nuevaFuncion = new Funcion(peliculaSeleccionada, salaSeleccionada, fechaHora, precio);

                if (funcion != null) {
                    nuevaFuncion.setId(funcion.getId());
                    nuevaFuncion.setAsientosDisponibles(funcion.getAsientosDisponibles());
                }

                return nuevaFuncion;

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error en el formato de los datos. Verifique la fecha (dd/MM/yyyy), hora (HH:mm) y precio (número).",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }

        return null;
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmarEliminacion() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar la función seleccionada?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION
        );
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Deshabilita funciones según los permisos del usuario
     */
    public void setPermisosLimitados(boolean limitado) {
        if (limitado) {
            btnEliminar.setEnabled(false);
            btnEliminar.setText("Eliminar (No permitido)");
        }
    }

    // Getters
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JTable getTablaFunciones() { return tablaFunciones; }
    public JComboBox<String> getCmbFiltroFecha() { return cmbFiltroFecha; }
}