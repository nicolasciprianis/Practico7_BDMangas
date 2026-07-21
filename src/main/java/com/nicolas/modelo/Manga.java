package com.nicolas.modelo;

import java.time.LocalDate;

public class Manga {

    private int id;
    private String titulo;
    private boolean publicado;
    private int capitulos;
    private LocalDate fechaInicio;

    public Manga(int id, String titulo, boolean publicado, int capitulos, LocalDate fechaInicio) {
        this.id = id;
        this.titulo = titulo;
        this.publicado = publicado;
        this.capitulos = capitulos;
        this.fechaInicio = fechaInicio;
    }

    public Manga(String titulo, boolean publicado, int capitulos, LocalDate fechaInicio) {
        this(0, titulo, publicado, capitulos, fechaInicio);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public boolean isPublicado() { return publicado; }
    public void setPublicado(boolean publicado) { this.publicado = publicado; }
    public int getCapitulos() { return capitulos; }
    public void setCapitulos(int capitulos) { this.capitulos = capitulos; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    @Override
    public String toString() { return titulo; }
}