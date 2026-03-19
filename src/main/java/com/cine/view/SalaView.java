package com.cine.view;

import com.cine.model.Sala;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista para la gestión de salas (CRUD).
 */
public class SalaView extends JFrame {
    private JTable tablaSalas;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnActualizar;
    private JButton btnVolver;

    public SalaView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Salas de Cine");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAgregar = new JButton("Agregar Sala");
        btnActualizar = new JButton("Actualizar Lista");
        topPanel.add(btnAgregar);
        topPanel.add(btnActualizar);
        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        String[] columnNames = {"ID", "Nombre", "Capacidad", "Características"};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaSalas = new JTable(modeloTabla);
        tablaSalas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaSalas);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnEditar = new JButton("Editar Sala");
        btnEliminar = new JButton("Eliminar Sala");
        btnVolver = new JButton("Volver al Dashboard");
        bottomPanel.add(btnEditar);
        bottomPanel.add(btnEliminar);
        bottomPanel.add(btnVolver);
        return bottomPanel;
    }

    public void actualizarTablaSalas(List<Sala> salas) {
        modeloTabla.setRowCount(0);
        for (Sala sala : salas) {
            Object[] rowData = {
                    sala.getId(),
                    sala.getNombre(),
                    sala.getCapacidad() + " asientos",
                    sala.getCaracteristicas()
            };
            modeloTabla.addRow(rowData);
        }
    }

    public Sala mostrarFormularioSala(Sala sala) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));

        JTextField txtNombre = new JTextField(20);
        JTextField txtCapacidad = new JTextField(20);
        JTextArea txtCaracteristicas = new JTextArea(3, 20);
        JScrollPane scrollCaracteristicas = new JScrollPane(txtCaracteristicas);

        if (sala != null) {
            txtNombre.setText(sala.getNombre());
            txtCapacidad.setText(String.valueOf(sala.getCapacidad()));
            txtCaracteristicas.setText(sala.getCaracteristicas());
        }

        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Capacidad:"));
        panel.add(txtCapacidad);
        panel.add(new JLabel("Características:"));
        panel.add(scrollCaracteristicas);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                sala == null ? "Agregar Sala" : "Editar Sala",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            if (txtNombre.getText().trim().isEmpty() || txtCapacidad.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Los campos Nombre y Capacidad son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            try {
                Sala nuevaSala = new Sala();
                nuevaSala.setNombre(txtNombre.getText().trim());
                nuevaSala.setCapacidad(Integer.parseInt(txtCapacidad.getText().trim()));
                nuevaSala.setCaracteristicas(txtCaracteristicas.getText().trim());

                if (sala != null) {
                    nuevaSala.setId(sala.getId());
                }

                return nuevaSala;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "La capacidad debe ser un número entero.",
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
                "¿Está seguro de que desea eliminar la sala seleccionada?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION
        );
        return result == JOptionPane.YES_OPTION;
    }

    // Getters
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnVolver() { return btnVolver; }
    public JTable getTablaSalas() { return tablaSalas; }
}