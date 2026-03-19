package com.cine.view;

import com.cine.model.Pelicula;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PeliculaView extends JFrame {
    private JTable tablaPeliculas;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnActualizar;
    private JButton btnVolver;
    private JTextField txtBuscar;

    public PeliculaView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Gestión de Películas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAgregar = new JButton("Agregar Película");
        btnActualizar = new JButton("Actualizar Lista");
        topPanel.add(btnAgregar);
        topPanel.add(btnActualizar);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(15);
        topPanel.add(txtBuscar);
        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        String[] columnNames = {"ID", "Título", "Género", "Duración", "Clasificación", "Sinopsis", "Imagen"};
        modeloTabla = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaPeliculas = new JTable(modeloTabla);
        tablaPeliculas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaPeliculas);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnEditar = new JButton("Editar Película");
        btnEliminar = new JButton("Eliminar Película");
        btnVolver = new JButton("Volver al Dashboard");
        bottomPanel.add(btnEditar);
        bottomPanel.add(btnEliminar);
        bottomPanel.add(btnVolver);
        return bottomPanel;
    }

    public void actualizarTablaPeliculas(List<Pelicula> peliculas) {
        modeloTabla.setRowCount(0);
        for (Pelicula pelicula : peliculas) {
            Object[] rowData = {
                    pelicula.getId(),
                    pelicula.getTitulo(),
                    pelicula.getGenero(),
                    pelicula.getDuracionFormateada(),
                    pelicula.getClasificacion(),
                    pelicula.getSinopsis(),
                    pelicula.getImagenPath() != null ? pelicula.getImagenPath() : "Sin imagen"
            };
            modeloTabla.addRow(rowData);
        }
    }

    public Pelicula mostrarFormularioPelicula(Pelicula pelicula) {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField txtTitulo = new JTextField(20);
        JTextField txtGenero = new JTextField(20);
        JTextField txtDuracion = new JTextField(20);
        JTextField txtClasificacion = new JTextField(20);
        JTextArea txtSinopsis = new JTextArea(3, 20);
        JScrollPane scrollSinopsis = new JScrollPane(txtSinopsis);

        // Nuevo campo para imagen
        JTextField txtImagenPath = new JTextField(20);
        JButton btnSeleccionarImagen = new JButton("Seleccionar...");

        if (pelicula != null) {
            txtTitulo.setText(pelicula.getTitulo());
            txtGenero.setText(pelicula.getGenero());
            txtDuracion.setText(String.valueOf(pelicula.getDuracion()));
            txtClasificacion.setText(pelicula.getClasificacion());
            txtSinopsis.setText(pelicula.getSinopsis());
            txtImagenPath.setText(pelicula.getImagenPath());
        }

        panel.add(new JLabel("Título:"));
        panel.add(txtTitulo);
        panel.add(new JLabel("Género:"));
        panel.add(txtGenero);
        panel.add(new JLabel("Duración (minutos):"));
        panel.add(txtDuracion);
        panel.add(new JLabel("Clasificación:"));
        panel.add(txtClasificacion);
        panel.add(new JLabel("Sinopsis:"));
        panel.add(scrollSinopsis);
        panel.add(new JLabel("Ruta de Imagen:"));

        JPanel panelImagen = new JPanel(new BorderLayout());
        panelImagen.add(txtImagenPath, BorderLayout.CENTER);
        panelImagen.add(btnSeleccionarImagen, BorderLayout.EAST);
        panel.add(panelImagen);

        btnSeleccionarImagen.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Imágenes", "jpg", "jpeg", "png", "gif"));

            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                txtImagenPath.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                pelicula == null ? "Agregar Película" : "Editar Película",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            if (txtTitulo.getText().trim().isEmpty() ||
                    txtDuracion.getText().trim().isEmpty() ||
                    txtClasificacion.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Los campos Título, Duración y Clasificación son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            Pelicula nuevaPelicula = new Pelicula();
            nuevaPelicula.setTitulo(txtTitulo.getText().trim());
            nuevaPelicula.setGenero(txtGenero.getText().trim());

            try {
                nuevaPelicula.setDuracion(Integer.parseInt(txtDuracion.getText().trim()));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "La duración debe ser un número entero.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            nuevaPelicula.setClasificacion(txtClasificacion.getText().trim());
            nuevaPelicula.setSinopsis(txtSinopsis.getText().trim());
            nuevaPelicula.setImagenPath(txtImagenPath.getText().trim());

            if (pelicula != null) {
                nuevaPelicula.setId(pelicula.getId());
            }

            return nuevaPelicula;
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
                "¿Está seguro de que desea eliminar la película seleccionada?",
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
    public JTable getTablaPeliculas() { return tablaPeliculas; }
    public JTextField getTxtBuscar() { return txtBuscar; }
}
