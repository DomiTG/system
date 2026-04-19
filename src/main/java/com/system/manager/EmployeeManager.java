package com.system.manager;

import com.system.Database;
import com.system.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EmployeeManager – obsahuje CRUD operace pro tabulku employees.
 */
public class EmployeeManager {

    /** Přidá nového pracovníka do databáze a vrátí jeho id. */
    public int add(String jmeno, String prijmeni, String pozice,
                   String telefon, String email) throws SQLException {
        String sql = "INSERT INTO employees (jmeno, prijmeni, pozice, telefon, email) VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, jmeno);
            ps.setString(2, prijmeni);
            ps.setString(3, pozice);
            ps.setString(4, telefon);
            ps.setString(5, email);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /** Vrátí seznam všech pracovníků. */
    public List<Employee> getAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT id, jmeno, prijmeni, pozice, telefon, email FROM employees ORDER BY id";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Vrátí jednoho pracovníka podle id (nebo null). */
    public Employee getById(int id) throws SQLException {
        String sql = "SELECT id, jmeno, prijmeni, pozice, telefon, email FROM employees WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    /** Aktualizuje záznam pracovníka. */
    public boolean update(int id, String jmeno, String prijmeni, String pozice,
                          String telefon, String email) throws SQLException {
        String sql = "UPDATE employees SET jmeno=?, prijmeni=?, pozice=?, telefon=?, email=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jmeno);
            ps.setString(2, prijmeni);
            ps.setString(3, pozice);
            ps.setString(4, telefon);
            ps.setString(5, email);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Smaže pracovníka podle id. */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Pomocná metoda – převede řádek ResultSetu na objekt Employee
    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("id"),
                rs.getString("jmeno"),
                rs.getString("prijmeni"),
                rs.getString("pozice"),
                rs.getString("telefon"),
                rs.getString("email")
        );
    }
}
