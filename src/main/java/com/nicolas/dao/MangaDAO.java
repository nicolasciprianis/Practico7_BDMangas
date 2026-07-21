package com.nicolas.dao;

import com.nicolas.modelo.Manga;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MangaDAO {

    public void crear(Manga manga) throws SQLException {
        String sql = "INSERT INTO mangas (titulo, publicado, capitulos, fecha_inicio) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, manga.getTitulo());
            ps.setBoolean(2, manga.isPublicado());
            ps.setInt(3, manga.getCapitulos());
            ps.setDate(4, Date.valueOf(manga.getFechaInicio()));
            ps.executeUpdate();
        }
    }

    public void actualizar(Manga manga) throws SQLException {
        String sql = "UPDATE mangas SET titulo=?, publicado=?, capitulos=?, fecha_inicio=? WHERE id=?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, manga.getTitulo());
            ps.setBoolean(2, manga.isPublicado());
            ps.setInt(3, manga.getCapitulos());
            ps.setDate(4, Date.valueOf(manga.getFechaInicio()));
            ps.setInt(5, manga.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM mangas WHERE id=?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Manga> listar(String busqueda, int pagina, int porPagina) throws SQLException {
        int offset = (pagina - 1) * porPagina;
        String sql = "SELECT * FROM mangas WHERE titulo LIKE ? ORDER BY id LIMIT ? OFFSET ?";
        List<Manga> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + busqueda + "%");
            ps.setInt(2, porPagina);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int contarTotal(String busqueda) throws SQLException {
        String sql = "SELECT COUNT(*) FROM mangas WHERE titulo LIKE ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + busqueda + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Manga mapear(ResultSet rs) throws SQLException {
        return new Manga(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getBoolean("publicado"),
                rs.getInt("capitulos"),
                rs.getDate("fecha_inicio").toLocalDate()
        );
    }
}