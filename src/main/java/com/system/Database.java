package com.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database – spravuje připojení k SQLite databázi a vytvoří tabulky při prvním spuštění.
 *
 * SQLite ukládá data do souboru "system.db" ve stejné složce, ze které spouštíte program.
 */
public class Database {

    // Cesta k databázovému souboru
    private static final String URL = "jdbc:sqlite:system.db";

    /**
     * Otevře (nebo vytvoří) připojení k databázi.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    /**
     * Inicializuje databázi – vytvoří tabulky, pokud ještě neexistují.
     * Voláme jednou při startu aplikace.
     */
    public static void initialize() {
        String createEmployees =
            "CREATE TABLE IF NOT EXISTS employees (" +
            "  id        INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  jmeno     TEXT    NOT NULL," +   // křestní jméno
            "  prijmeni  TEXT    NOT NULL," +   // příjmení
            "  pozice    TEXT    NOT NULL," +   // pracovní pozice
            "  telefon   TEXT," +               // telefon
            "  email     TEXT" +                // e-mail
            ")";

        String createInventory =
            "CREATE TABLE IF NOT EXISTS inventory (" +
            "  id        INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nazev     TEXT    NOT NULL," +   // název položky
            "  kod       TEXT    NOT NULL UNIQUE," + // unikátní kód
            "  mnozstvi  INTEGER NOT NULL DEFAULT 0," + // množství na skladě
            "  umisteni  TEXT," +               // umístění ve skladu
            "  cena      REAL    NOT NULL DEFAULT 0" + // cena za kus
            ")";

        String createProjects =
            "CREATE TABLE IF NOT EXISTS projects (" +
            "  id      INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  nazev   TEXT NOT NULL," +         // název projektu
            "  popis   TEXT" +                  // stručný popis
            ")";

        String createTasks =
            "CREATE TABLE IF NOT EXISTS tasks (" +
            "  id           INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  project_id   INTEGER NOT NULL," + // FK → projects
            "  employee_id  INTEGER," +          // FK → employees (může být null)
            "  nazev        TEXT NOT NULL," +    // název úkolu
            "  popis        TEXT," +             // popis úkolu
            "  FOREIGN KEY (project_id)  REFERENCES projects(id)  ON DELETE CASCADE," +
            "  FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL" +
            ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Zapněte podporu cizích klíčů (SQLite ji má vypnutou defaultně)
            stmt.execute("PRAGMA foreign_keys = ON");

            stmt.execute(createEmployees);
            stmt.execute(createInventory);
            stmt.execute(createProjects);
            stmt.execute(createTasks);

            System.out.println("Databáze připravena (system.db).");

        } catch (SQLException e) {
            System.err.println("Chyba při inicializaci databáze: " + e.getMessage());
            System.exit(1);
        }
    }
}
