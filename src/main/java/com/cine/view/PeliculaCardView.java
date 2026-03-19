package com.cine.view;

import com.cine.model.Pelicula;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaCardView extends JFrame {
    private JPanel panelPrincipal;
    private JButton btnVolver;
    private JButton btnAgregar;
    private JScrollPane scrollPane;
    private JComboBox<String> cmbFiltroGenero;
    private JButton btnFiltrar;

    public PeliculaCardView() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Cartelera de Cine - Vista Taquilla");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Panel superior con controles
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Panel principal para las tarjetas con GridLayout 3x3
        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new GridLayout(0, 3, 20, 20)); // 3 columnas, espaciado 20px
        panelPrincipal.setBackground(new Color(240, 240, 240));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Scroll pane para el panel principal
        scrollPane = new JScrollPane(panelPrincipal);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Scroll más suave
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(70, 130, 180));

        // Panel izquierdo con botones
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(new Color(70, 130, 180));
        btnAgregar = new JButton("Agregar Película");
        btnVolver = new JButton("Volver");
        leftPanel.add(btnAgregar);
        leftPanel.add(btnVolver);

        // Panel derecho con filtros
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(new Color(70, 130, 180));
        rightPanel.add(new JLabel("Filtrar por género:"));
        cmbFiltroGenero = new JComboBox<>(new String[]{"Todos", "Acción", "Ciencia Ficción", "Animación"});
        btnFiltrar = new JButton("Filtrar");
        rightPanel.add(cmbFiltroGenero);
        rightPanel.add(btnFiltrar);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);

        return topPanel;
    }

    public void actualizarCartelera(List<Pelicula> peliculas) {
        panelPrincipal.removeAll();

        if (peliculas.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay películas en cartelera", JLabel.CENTER);
            lblVacio.setFont(new Font("Arial", Font.BOLD, 16));
            lblVacio.setForeground(Color.GRAY);
            panelPrincipal.add(lblVacio);
        } else {
            for (Pelicula pelicula : peliculas) {
                JPanel card = crearTarjetaPelicula(pelicula);
                panelPrincipal.add(card);
            }

            // Añadir paneles vacíos si es necesario para mantener el grid 3x3
            int resto = peliculas.size() % 3;
            if (resto != 0) {
                for (int i = resto; i < 3; i++) {
                    panelPrincipal.add(createEmptyCard());
                }
            }
        }

        panelPrincipal.revalidate();
        panelPrincipal.repaint();
    }

    /**
     * Crea una tarjeta vacía para mantener el layout del grid
     */
    private JPanel createEmptyCard() {
        JPanel emptyCard = new JPanel();
        emptyCard.setBackground(new Color(240, 240, 240));
        emptyCard.setBorder(BorderFactory.createEmptyBorder());
        return emptyCard;
    }

    private JPanel crearTarjetaPelicula(Pelicula pelicula) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Panel para la imagen del póster
        JPanel panelImagen = new JPanel(new BorderLayout());
        panelImagen.setBackground(Color.LIGHT_GRAY);

        JLabel lblImagen = cargarImagenPelicula(pelicula);
        panelImagen.add(lblImagen, BorderLayout.CENTER);
        card.add(panelImagen, BorderLayout.NORTH);

        // Panel para la información de la película
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);

        // TÍTULO CENTRADO - Usando el método mejorado
        JLabel lblTitulo = createCenteredTitleLabel(pelicula.getTitulo());
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Género
        JLabel lblGenero = new JLabel(pelicula.getGenero());
        lblGenero.setFont(new Font("Arial", Font.ITALIC, 12));
        lblGenero.setForeground(Color.DARK_GRAY);
        lblGenero.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Duración
        JLabel lblDuracion = new JLabel(pelicula.getDuracionFormateada());
        lblDuracion.setFont(new Font("Arial", Font.PLAIN, 12));
        lblDuracion.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Clasificación con color según la clasificación
        JLabel lblClasificacion = new JLabel("Clas: " + pelicula.getClasificacion());
        lblClasificacion.setFont(new Font("Arial", Font.BOLD, 12));
        lblClasificacion.setForeground(getColorClasificacion(pelicula.getClasificacion()));
        lblClasificacion.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Botón de ver detalles
        JButton btnDetalles = new JButton("Ver Detalles");
        btnDetalles.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDetalles.setMaximumSize(new Dimension(120, 25));
        btnDetalles.putClientProperty("peliculaId", pelicula.getId());

        // Agregar componentes al panel de información
        panelInfo.add(Box.createVerticalStrut(10));
        panelInfo.add(lblTitulo);
        panelInfo.add(Box.createVerticalStrut(8));
        panelInfo.add(lblGenero);
        panelInfo.add(Box.createVerticalStrut(5));
        panelInfo.add(lblDuracion);
        panelInfo.add(Box.createVerticalStrut(5));
        panelInfo.add(lblClasificacion);
        panelInfo.add(Box.createVerticalStrut(10));
        panelInfo.add(btnDetalles);

        card.add(panelInfo, BorderLayout.CENTER);

        return card;
    }

    /**
     * Método mejorado para títulos centrados que maneja textos largos
     */
    private JLabel createCenteredTitleLabel(String texto) {
        JLabel label = new JLabel();
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Si el título es muy largo, dividirlo en múltiples líneas
        if (texto.length() > 25) {
            String[] palabras = texto.split(" ");
            StringBuilder lineaActual = new StringBuilder();
            List<String> lineas = new ArrayList<>();

            for (String palabra : palabras) {
                if (lineaActual.length() + palabra.length() + 1 <= 25) {
                    if (lineaActual.length() > 0) lineaActual.append(" ");
                    lineaActual.append(palabra);
                } else {
                    lineas.add(lineaActual.toString());
                    lineaActual = new StringBuilder(palabra);
                }
            }
            if (lineaActual.length() > 0) {
                lineas.add(lineaActual.toString());
            }

            // Construir HTML con todas las líneas centradas
            StringBuilder html = new StringBuilder("<html><div style='text-align:center; width:180px; padding:0; margin:0;'>");
            for (int i = 0; i < lineas.size(); i++) {
                if (i > 0) html.append("<br>");
                html.append(lineas.get(i));
            }
            html.append("</div></html>");

            label.setText(html.toString());
        } else {
            // Título corto, centrado simple
            label.setText("<html><div style='text-align:center; width:180px; padding:0; margin:0;'>" + texto + "</div></html>");
        }

        return label;
    }

    /**
     * Crea un JLabel con texto ajustado automáticamente (para otros textos)
     */
    private JLabel createWrappedLabel(String text, int style, int size, int maxWidth) {
        JLabel label = new JLabel("<html><div style='text-align:center; width:" + maxWidth + "px; padding:0px; margin:0px;'>" + text + "</div></html>");
        label.setFont(new Font("Arial", style, size));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    /**
     * Devuelve un color según la clasificación de la película
     */
    private Color getColorClasificacion(String clasificacion) {
        switch (clasificacion.toUpperCase()) {
            case "G":
                return new Color(0, 128, 0); // Verde
            case "PG":
                return new Color(255, 165, 0); // Naranja
            case "PG-13":
                return new Color(255, 140, 0); // Naranja oscuro
            case "R":
                return new Color(220, 20, 60); // Rojo
            default:
                return Color.RED;
        }
    }

    private JLabel cargarImagenPelicula(Pelicula pelicula) {
        JLabel lblImagen = new JLabel();
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        lblImagen.setVerticalAlignment(JLabel.CENTER);

        // Tamaño flexible para la imagen
        int anchoImagen = 180;
        int altoImagen = 250;

        if (pelicula.getImagenPath() != null && !pelicula.getImagenPath().isEmpty()) {
            try {
                java.net.URL imageURL = getClass().getResource(pelicula.getImagenPath());
                if (imageURL != null) {
                    ImageIcon iconoOriginal = new ImageIcon(imageURL);
                    Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(anchoImagen, altoImagen, Image.SCALE_SMOOTH);
                    lblImagen.setIcon(new ImageIcon(imagenEscalada));
                    System.out.println("✅ Imagen cargada: " + pelicula.getImagenPath());
                } else {
                    java.io.File file = new java.io.File("src/main/resources" + pelicula.getImagenPath());
                    if (file.exists()) {
                        ImageIcon iconoOriginal = new ImageIcon(file.getAbsolutePath());
                        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(anchoImagen, altoImagen, Image.SCALE_SMOOTH);
                        lblImagen.setIcon(new ImageIcon(imagenEscalada));
                        System.out.println("✅ Imagen cargada desde archivo: " + file.getAbsolutePath());
                    } else {
                        System.err.println("❌ No se pudo encontrar la imagen: " + pelicula.getImagenPath());
                        lblImagen = crearPlaceholderImagen("Imagen no encontrada", anchoImagen, altoImagen);
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Error cargando imagen: " + pelicula.getImagenPath() + " - " + e.getMessage());
                lblImagen = crearPlaceholderImagen("Error cargando", anchoImagen, altoImagen);
            }
        } else {
            lblImagen = crearPlaceholderImagen("Sin imagen", anchoImagen, altoImagen);
        }

        return lblImagen;
    }

    private JLabel crearPlaceholderImagen(String mensaje, int ancho, int alto) {
        JLabel placeholder = new JLabel("<html><div style='text-align:center;'>" + mensaje + "</div></html>");
        placeholder.setHorizontalAlignment(JLabel.CENTER);
        placeholder.setForeground(Color.GRAY);
        placeholder.setOpaque(true);
        placeholder.setBackground(new Color(220, 220, 220));
        placeholder.setPreferredSize(new Dimension(ancho, alto));
        placeholder.setFont(new Font("Arial", Font.PLAIN, 11));
        return placeholder;
    }

    public void mostrarDetallesPelicula(Pelicula pelicula) {
        JDialog dialog = new JDialog(this, "Detalles de Película", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));

        JLabel lblImagen = new JLabel();
        if (pelicula.getImagenPath() != null && !pelicula.getImagenPath().isEmpty()) {
            try {
                java.net.URL imageURL = getClass().getResource(pelicula.getImagenPath());
                if (imageURL != null) {
                    ImageIcon iconoOriginal = new ImageIcon(imageURL);
                    Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                    lblImagen.setIcon(new ImageIcon(imagenEscalada));
                } else {
                    lblImagen.setText("Imagen no encontrada");
                }
            } catch (Exception e) {
                lblImagen.setText("Error cargando imagen");
            }
        } else {
            lblImagen.setText("Sin Imagen");
        }
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        lblImagen.setPreferredSize(new Dimension(150, 200));

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));

        // Título centrado también en el diálogo de detalles
        JLabel lblTitulo = new JLabel("<html><div style='text-align:center;'>" + pelicula.getTitulo() + "</div></html>");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblGenero = new JLabel("Género: " + pelicula.getGenero());
        lblGenero.setFont(new Font("Arial", Font.PLAIN, 14));
        lblGenero.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDuracion = new JLabel("Duración: " + pelicula.getDuracionFormateada());
        lblDuracion.setFont(new Font("Arial", Font.PLAIN, 14));
        lblDuracion.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblClasificacion = new JLabel("Clasificación: " + pelicula.getClasificacion());
        lblClasificacion.setFont(new Font("Arial", Font.BOLD, 14));
        lblClasificacion.setForeground(getColorClasificacion(pelicula.getClasificacion()));
        lblClasificacion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelInfo.add(lblTitulo);
        panelInfo.add(Box.createVerticalStrut(10));
        panelInfo.add(lblGenero);
        panelInfo.add(lblDuracion);
        panelInfo.add(lblClasificacion);

        panelSuperior.add(lblImagen, BorderLayout.WEST);
        panelSuperior.add(panelInfo, BorderLayout.CENTER);

        JTextArea txtSinopsis = new JTextArea(pelicula.getSinopsis());
        txtSinopsis.setLineWrap(true);
        txtSinopsis.setWrapStyleWord(true);
        txtSinopsis.setEditable(false);
        txtSinopsis.setBackground(panel.getBackground());
        txtSinopsis.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollSinopsis = new JScrollPane(txtSinopsis);
        scrollSinopsis.setBorder(BorderFactory.createTitledBorder("Sinopsis"));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialog.dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnCerrar);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(scrollSinopsis, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // ===== GETTERS PARA LOS BOTONES =====
    public JButton getBtnVolver() { return btnVolver; }
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnFiltrar() { return btnFiltrar; }
    public JComboBox<String> getCmbFiltroGenero() { return cmbFiltroGenero; }
}