package com.system.manager;

import com.system.Database;
import com.system.model.Project;
import com.system.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProjectManager – CRUD operace pro projekty a jejich úkoly.
 */
public class ProjectManager {

    // -------------------------------------------------------------------------
    // Projekty
    // -------------------------------------------------------------------------

    /** Přidá nový projekt a vrátí jeho id. */
    public int addProject(String nazev, String popis) throws SQLException {
        String sql = "INSERT INTO projects (nazev, popis) VALUES (?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nazev);
            ps.setString(2, popis);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /** Vrátí seznam všech projektů. */
    public List<Project> getAllProjects() throws SQLException {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT id, nazev, popis FROM projects ORDER BY id";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Project(rs.getInt("id"), rs.getString("nazev"), rs.getString("popis")));
            }
        }
        return list;
    }

    /** Vrátí projekt podle id (nebo null). */
    public Project getProjectById(int id) throws SQLException {
        String sql = "SELECT id, nazev, popis FROM projects WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next()
                    ? new Project(rs.getInt("id"), rs.getString("nazev"), rs.getString("popis"))
                    : null;
        }
    }

    /** Aktualizuje projekt. */
    public boolean updateProject(int id, String nazev, String popis) throws SQLException {
        String sql = "UPDATE projects SET nazev=?, popis=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nazev);
            ps.setString(2, popis);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Smaže projekt (a kaskádou všechny jeho úkoly). */
    public boolean deleteProject(int id) throws SQLException {
        String sql = "DELETE FROM projects WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Zapneme foreign_keys, aby CASCADE DELETE fungoval
            ps.getConnection().createStatement().execute("PRAGMA foreign_keys = ON");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------------------
    // Úkoly
    // -------------------------------------------------------------------------

    /** Přidá nový úkol k projektu (pracovník je volitelný). */
    public int addTask(int projectId, Integer employeeId, String nazev, String popis) throws SQLException {
        String sql = "INSERT INTO tasks (project_id, employee_id, nazev, popis) VALUES (?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, projectId);
            if (employeeId != null) ps.setInt(2, employeeId); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, nazev);
            ps.setString(4, popis);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    /** Vrátí všechny úkoly daného projektu (včetně jména přiřazeného pracovníka). */
    public List<Task> getTasksForProject(int projectId) throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql =
            "SELECT t.id, t.project_id, t.employee_id, t.nazev, t.popis, " +
            "       (e.jmeno || ' ' || e.prijmeni) AS emp_name " +
            "FROM tasks t " +
            "LEFT JOIN employees e ON e.id = t.employee_id " +
            "WHERE t.project_id = ? ORDER BY t.id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Task t = new Task(
                        rs.getInt("id"),
                        rs.getInt("project_id"),
                        rs.getObject("employee_id") != null ? rs.getInt("employee_id") : null,
                        rs.getString("nazev"),
                        rs.getString("popis")
                );
                t.setEmployeeName(rs.getString("emp_name"));
                list.add(t);
            }
        }
        return list;
    }

    /** Přiřadí pracovníka k úkolu. */
    public boolean assignEmployee(int taskId, int employeeId) throws SQLException {
        String sql = "UPDATE tasks SET employee_id = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setInt(2, taskId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Odebere přiřazení pracovníka z úkolu. */
    public boolean unassignEmployee(int taskId) throws SQLException {
        String sql = "UPDATE tasks SET employee_id = NULL WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Smaže úkol. */
    public boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        }
    }
}
