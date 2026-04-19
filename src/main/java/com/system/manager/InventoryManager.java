package com.system.manager;

import com.system.Database;
import com.system.model.InventoryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * InventoryManager – obsahuje CRUD operace pro tabulku inventory.
 */
public class InventoryManager {

    /** Přidá novou skladovou položku a vrátí její id. */
    public int add(String nazev, String kod, int mnozstvi,
                   String umisteni, double cena) throws SQLException {
        String sql = "INSERT INTO inventory (nazev, kod, mnozstvi, umisteni, cena) VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nazev);
            ps.setString(2, kod);
            ps.setInt(3, mnozstvi);
            ps.setString(4, umisteni);
            ps.setDouble(5, cena);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /** Vrátí seznam všech skladových položek. */
    public List<InventoryItem> getAll() throws SQLException {
        List<InventoryItem> list = new ArrayList<>();
        String sql = "SELECT id, nazev, kod, mnozstvi, umisteni, cena FROM inventory ORDER BY id";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Vrátí jednu položku podle id (nebo null). */
    public InventoryItem getById(int id) throws SQLException {
        String sql = "SELECT id, nazev, kod, mnozstvi, umisteni, cena FROM inventory WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    /** Aktualizuje skladovou položku. */
    public boolean update(int id, String nazev, String kod, int mnozstvi,
                          String umisteni, double cena) throws SQLException {
        String sql = "UPDATE inventory SET nazev=?, kod=?, mnozstvi=?, umisteni=?, cena=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nazev);
            ps.setString(2, kod);
            ps.setInt(3, mnozstvi);
            ps.setString(4, umisteni);
            ps.setDouble(5, cena);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Smaže položku ze skladu. */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Pomocná metoda – převede řádek ResultSetu na InventoryItem
    private InventoryItem mapRow(ResultSet rs) throws SQLException {
        return new InventoryItem(
                rs.getInt("id"),
                rs.getString("nazev"),
                rs.getString("kod"),
                rs.getInt("mnozstvi"),
                rs.getString("umisteni"),
                rs.getDouble("cena")
        );
    }
}
