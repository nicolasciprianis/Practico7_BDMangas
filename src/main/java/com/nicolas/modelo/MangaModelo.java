package com.nicolas.modelo;

import com.nicolas.dao.MangaDAO;
import org.apache.logging.log4j.*;

import java.beans.*;
import java.sql.SQLException;
import java.util.List;

public class MangaModelo {

    private static final Logger logger = LogManager.getRootLogger();

    private final MangaDAO dao = new MangaDAO();
    private final PropertyChangeSupport observado = new PropertyChangeSupport(this);

    private List<Manga> mangas;
    private String busqueda = "";
    private int pagina = 1;
    private int porPagina = 20;
    private int totalPaginas = 1;

    public void addObserver(PropertyChangeListener listener) {
        observado.addPropertyChangeListener(listener);
    }

    public void crear(Manga manga) throws SQLException {
        dao.crear(manga);
        logger.info("Manga creado: " + manga.getTitulo());
        recargar();
    }

    public void actualizar(Manga manga) throws SQLException {
        dao.actualizar(manga);
        logger.info("Manga actualizado: id=" + manga.getId() + " titulo=" + manga.getTitulo());
        recargar();
    }

    public void eliminar(int id) throws SQLException {
        dao.eliminar(id);
        logger.info("Manga eliminado: id=" + id);
        recargar();
    }

    public void buscar(String texto) throws SQLException {
        this.busqueda = texto;
        this.pagina = 1;
        logger.info("Busqueda: \"" + texto + "\"");
        recargar();
    }

    public void irAPagina(int nuevaPagina) throws SQLException {
        this.pagina = nuevaPagina;
        recargar();
    }

    private void recargar() throws SQLException {
        int total = dao.contarTotal(busqueda);
        this.totalPaginas = (int) Math.ceil((double) total / porPagina);
        if (totalPaginas == 0) totalPaginas = 1;
        if (pagina > totalPaginas) pagina = totalPaginas;
        this.mangas = dao.listar(busqueda, pagina, porPagina);
        observado.firePropertyChange("CAMBIO", null, this);
    }

    public void cargarInicial() throws SQLException {
        recargar();
    }

    public List<Manga> getMangas() { return mangas; }
    public int getPagina() { return pagina; }
    public int getTotalPaginas() { return totalPaginas; }
}