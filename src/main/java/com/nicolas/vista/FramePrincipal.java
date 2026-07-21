package com.nicolas.vista;

import com.nicolas.modelo.Manga;
import com.nicolas.modelo.MangaModelo;
import org.apache.logging.log4j.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public class FramePrincipal extends JFrame implements PropertyChangeListener {

    private static final Logger logger = LogManager.getRootLogger();

    private final MangaModelo modelo;

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField campoBusqueda;
    private JLabel labelPagina;
    private JButton btnAnterior;
    private JButton btnSiguiente;

    public FramePrincipal(MangaModelo modelo) {
        this.modelo = modelo;
        modelo.addObserver(this);

        setTitle("Mangas Populares");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 520);
        setLocationRelativeTo(null);

        add(crearPanelBusqueda(), BorderLayout.NORTH);
        add(new JScrollPane(crearTabla()), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        setVisible(true);

        try {
            modelo.cargarInicial();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage());
            logger.error("Error al cargar inicial: " + e.getMessage());
        }
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        campoBusqueda = new JTextField(24);
        JButton btnBuscar = new JButton("Buscar");

        btnBuscar.addActionListener(e -> buscar());
        campoBusqueda.addActionListener(e -> buscar());

        JButton btnNuevo = new JButton("+ Nuevo");
        btnNuevo.addActionListener(e -> abrirFormularioCrear());

        panel.add(new JLabel("Buscar:"));
        panel.add(campoBusqueda);
        panel.add(btnBuscar);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(btnNuevo);
        return panel;
    }

    private JTable crearTabla() {
        String[] columnas = {"ID", "Titulo", "Publicado", "Capitulos", "Fecha Inicio"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getColumnModel().getColumn(2).setMaxWidth(80);
        tabla.getColumnModel().getColumn(3).setMaxWidth(90);
        return tabla;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel paginacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        btnAnterior  = new JButton("< Anterior");
        btnSiguiente = new JButton("Siguiente >");
        labelPagina  = new JLabel("Pagina 1 de 1");

        btnAnterior.addActionListener(e -> paginaAnterior());
        btnSiguiente.addActionListener(e -> paginaSiguiente());

        paginacion.add(btnAnterior);
        paginacion.add(labelPagina);
        paginacion.add(btnSiguiente);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnEditar   = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");

        btnEditar.addActionListener(e -> abrirFormularioEditar());
        btnEliminar.addActionListener(e -> confirmarEliminar());

        acciones.add(btnEditar);
        acciones.add(btnEliminar);

        panel.add(paginacion, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.EAST);
        return panel;
    }

    private void buscar() {
        try {
            modelo.buscar(campoBusqueda.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en la busqueda: " + e.getMessage());
            logger.error("Error en busqueda: " + e.getMessage());
        }
    }

    private void abrirFormularioCrear() {
        FormularioManga form = new FormularioManga(this, null);
        form.setVisible(true);
        Manga nuevo = form.getResultado();
        if (nuevo == null) return;
        try {
            modelo.crear(nuevo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al crear: " + e.getMessage());
            logger.error("Error al crear manga: " + e.getMessage());
        }
    }

    private void abrirFormularioEditar() {
        Manga seleccionado = getMangaSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un manga primero.");
            return;
        }
        FormularioManga form = new FormularioManga(this, seleccionado);
        form.setVisible(true);
        Manga editado = form.getResultado();
        if (editado == null) return;
        try {
            modelo.actualizar(editado);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + e.getMessage());
            logger.error("Error al actualizar manga: " + e.getMessage());
        }
    }

    private void confirmarEliminar() {
        Manga seleccionado = getMangaSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un manga primero.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar \"" + seleccionado.getTitulo() + "\"?",
                "Confirmar eliminacion",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmacion != JOptionPane.YES_OPTION) return;
        try {
            modelo.eliminar(seleccionado.getId());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage());
            logger.error("Error al eliminar manga id=" + seleccionado.getId() + ": " + e.getMessage());
        }
    }

    private void paginaAnterior() {
        try {
            if (modelo.getPagina() > 1) modelo.irAPagina(modelo.getPagina() - 1);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            logger.error("Error paginacion: " + e.getMessage());
        }
    }

    private void paginaSiguiente() {
        try {
            if (modelo.getPagina() < modelo.getTotalPaginas()) modelo.irAPagina(modelo.getPagina() + 1);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            logger.error("Error paginacion: " + e.getMessage());
        }
    }

    private Manga getMangaSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return null;
        List<Manga> mangas = modelo.getMangas();
        if (fila >= mangas.size()) return null;
        return mangas.get(fila);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SwingUtilities.invokeLater(() -> {
            modeloTabla.setRowCount(0);
            for (Manga m : modelo.getMangas()) {
                modeloTabla.addRow(new Object[]{
                        m.getId(),
                        m.getTitulo(),
                        m.isPublicado() ? "Si" : "No",
                        m.getCapitulos(),
                        m.getFechaInicio()
                });
            }
            labelPagina.setText("Pagina " + modelo.getPagina() + " de " + modelo.getTotalPaginas());
            btnAnterior.setEnabled(modelo.getPagina() > 1);
            btnSiguiente.setEnabled(modelo.getPagina() < modelo.getTotalPaginas());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FramePrincipal(new MangaModelo()));
    }
}