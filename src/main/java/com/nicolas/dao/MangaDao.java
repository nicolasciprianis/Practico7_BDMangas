package com.nicolas.dao;

import com.nicolas.modelo.Manga;

import java.util.List;

public interface MangaDao extends Repository<Manga, Integer> {
    List<Manga> listar(String busqueda, int pagina, int porPagina);

    int contarTotal(String busqueda);
}