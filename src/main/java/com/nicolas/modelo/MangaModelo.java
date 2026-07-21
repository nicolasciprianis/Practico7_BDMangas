package com.nicolas.modelo;

import com.nicolas.config.HibernateSessionManager;
import com.nicolas.dao.HibernateMangaDao;
import com.nicolas.dao.MangaDao;
import com.nicolas.factory.MySqlPersistenceFactory;
import com.nicolas.factory.PersistenceFactory;
import org.apache.logging.log4j.*;

import java.beans.*;
import java.util.List;

public class MangaModelo {

    private static final Logger logger = LogManager.getRootLogger();

    private final MangaDao dao;
    private final PropertyChangeSupport observado = new PropertyChangeSupport(this);

    private List<Manga> mangas;
    private String busqueda = "";
    private int pagina = 1;
    private int porPagina = 20;
    private int totalPaginas = 1;

    public MangaModelo() {
        PersistenceFactory persistenceFactory = new MySqlPersistenceFactory();
        HibernateSessionManager.initialize(persistenceFactory);
        this.dao = new HibernateMangaDao();
    }

    public void addObserver(PropertyChangeListener listener) {
        observado.addPropertyChangeListener(listener);
    }

    public void crear(Manga manga) {
        dao.save(manga);
        logger.info("Manga creado: " + manga.getTitulo());
        recargar();
    }

    public void actualizar(Manga manga) {
        dao.update(manga);
        logger.info("Manga actualizado: id=" + manga.getId() + " titulo=" + manga.getTitulo());
        recargar();
    }

    public void eliminar(int id) {
        dao.deleteById(id);
        logger.info("Manga eliminado: id=" + id);
        recargar();
    }

    public void buscar(String texto) {
        this.busqueda = texto;
        this.pagina = 1;
        logger.info("Busqueda: \"" + texto + "\"");
        recargar();
    }

    public void irAPagina(int nuevaPagina) {
        this.pagina = nuevaPagina;
        recargar();
    }

    private void recargar() {
        int total = dao.contarTotal(busqueda);
        this.totalPaginas = (int) Math.ceil((double) total / porPagina);
        if (totalPaginas == 0) totalPaginas = 1;
        if (pagina > totalPaginas) pagina = totalPaginas;
        this.mangas = dao.listar(busqueda, pagina, porPagina);
        observado.firePropertyChange("CAMBIO", null, this);
    }

    public void cargarInicial() {
        recargar();
    }

    public List<Manga> getMangas() { return mangas; }
    public int getPagina() { return pagina; }
    public int getTotalPaginas() { return totalPaginas; }
}