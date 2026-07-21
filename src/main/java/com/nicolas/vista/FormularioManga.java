package com.nicolas.vista;

import com.nicolas.modelo.Manga;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FormularioManga extends JDialog {

    private JTextField campoTitulo;
    private JCheckBox campoPublicado;
    private JTextField campoCapitulos;
    private JTextField campoFecha;

    private Manga resultado;

    public FormularioManga(Frame padre, Manga manga) {
        super(padre, manga == null ? "Nuevo Manga" : "Editar Manga", true);
        setLayout(new BorderLayout(10, 10));
        setSize(380, 260);
        setLocationRelativeTo(padre);
        setResizable(false);

        JPanel campos = new JPanel(new GridLayout(4, 2, 8, 8));
        campos.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));

        campoTitulo    = new JTextField();
        campoPublicado = new JCheckBox("En publicacion");
        campoCapitulos = new JTextField();
        campoFecha     = new JTextField("YYYY-MM-DD");

        campos.add(new JLabel("Titulo:"));      campos.add(campoTitulo);
        campos.add(new JLabel("Estado:"));      campos.add(campoPublicado);
        campos.add(new JLabel("Capitulos:"));   campos.add(campoCapitulos);
        campos.add(new JLabel("Fecha inicio:")); campos.add(campoFecha);

        if (manga != null) {
            campoTitulo.setText(manga.getTitulo());
            campoPublicado.setSelected(manga.isPublicado());
            campoCapitulos.setText(String.valueOf(manga.getCapitulos()));
            campoFecha.setText(manga.getFechaInicio().toString());
        }

        JButton btnGuardar  = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar(manga));
        btnCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        add(campos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void guardar(Manga original) {
        String titulo = campoTitulo.getText().trim();
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El titulo no puede estar vacio.");
            return;
        }
        if (titulo.length() > 200) {
            JOptionPane.showMessageDialog(this, "El titulo no puede superar 200 caracteres.");
            return;
        }

        int capitulos;
        try {
            capitulos = Integer.parseInt(campoCapitulos.getText().trim());
            if (capitulos < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capitulos debe ser un numero entero mayor o igual a 0.");
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(campoFecha.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Fecha invalida. Usa el formato YYYY-MM-DD.");
            return;
        }

        if (original == null) {
            resultado = new Manga(titulo, campoPublicado.isSelected(), capitulos, fecha);
        } else {
            original.setTitulo(titulo);
            original.setPublicado(campoPublicado.isSelected());
            original.setCapitulos(capitulos);
            original.setFechaInicio(fecha);
            resultado = original;
        }
        dispose();
    }

    public Manga getResultado() { return resultado; }
}