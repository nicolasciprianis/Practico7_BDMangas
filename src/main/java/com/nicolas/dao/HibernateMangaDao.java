package com.nicolas.dao;

import com.nicolas.modelo.Manga;

import java.util.List;

public class HibernateMangaDao extends AbstractHibernateRepository<Manga, Integer> implements MangaDao {

    public HibernateMangaDao() {
        super(Manga.class);
    }

    @Override
    public List<Manga> listar(String busqueda, int pagina, int porPagina) {
        int primerResultado = (pagina - 1) * porPagina;
        return executeRead(session -> session.createQuery(
                        "from Manga m where m.titulo like :busqueda order by m.id",
                        Manga.class)
                .setParameter("busqueda", "%" + busqueda + "%")
                .setFirstResult(primerResultado)
                .setMaxResults(porPagina)
                .getResultList());
    }

    @Override
    public int contarTotal(String busqueda) {
        return executeRead(session -> session.createQuery(
                        "select count(m) from Manga m where m.titulo like :busqueda",
                        Long.class)
                .setParameter("busqueda", "%" + busqueda + "%")
                .getSingleResult()
                .intValue());
    }
}