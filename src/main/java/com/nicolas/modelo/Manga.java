package com.nicolas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "mangas")
public class Manga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false)
    private boolean publicado;

    @Column(nullable = false)
    private int capitulos;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    public Manga() {
    }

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