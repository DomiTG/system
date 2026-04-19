package com.system.ui;

import com.system.manager.EmployeeManager;
import com.system.manager.ProjectManager;
import com.system.model.Employee;
import com.system.model.Project;
import com.system.model.Task;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * ProjectMenu – terminálové menu pro správu projektů a úkolů.
 */
public class ProjectMenu {

    private final ProjectManager  projectManager  = new ProjectManager();
    private final EmployeeManager employeeManager = new EmployeeManager();
    private final Scanner scanner;

    public ProjectMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Hlavní smyčka menu projektů. */
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== SPRÁVA PROJEKTŮ ==========");
            System.out.println("1. Zobrazit všechny projekty");
            System.out.println("2. Přidat projekt");
            System.out.println("3. Upravit projekt");
            System.out.println("4. Smazat projekt");
            System.out.println("5. Zobrazit úkoly projektu");
            System.out.println("6. Přidat úkol do projektu");
            System.out.println("7. Přiřadit pracovníka k úkolu");
            System.out.println("8. Smazat úkol");
            System.out.println("0. Zpět do hlavního menu");
            System.out.print("Volba: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listProjects();
                case "2" -> addProject();
                case "3" -> editProject();
                case "4" -> deleteProject();
                case "5" -> listTasks();
                case "6" -> addTask();
                case "7" -> assignEmployee();
                case "8" -> deleteTask();
                case "0" -> running = false;
                default  -> System.out.println("Neplatná volba, zkuste znovu.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Projekty
    // -------------------------------------------------------------------------

    private void listProjects() {
        try {
            List<Project> projects = projectManager.getAllProjects();
            if (projects.isEmpty()) { System.out.println("Žádné projekty nenalezeny."); return; }
            System.out.println("\n--- Projekty ---");
            for (Project p : projects) System.out.println(p);
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    private void addProject() {
        System.out.println("\n--- Přidat projekt ---");
        System.out.print("Název projektu: ");
        String nazev = scanner.nextLine().trim();
        System.out.print("Popis (Enter = přeskočit): ");
        String popis = scanner.nextLine().trim();

        if (nazev.isEmpty()) { System.out.println("Název je povinný."); return; }

        try {
            int id = projectManager.addProject(nazev, popis.isEmpty() ? null : popis);
            System.out.println("Projekt přidán s ID: " + id);
        } catch (SQLException e) {
            System.err.println("Chyba při přidávání: " + e.getMessage());
        }
    }

    private void editProject() {
        listProjects();
        System.out.print("\nZadejte ID projektu k úpravě: ");
        int id = readInt();
        if (id < 0) return;

        try {
            Project p = projectManager.getProjectById(id);
            if (p == null) { System.out.println("Projekt nenalezen."); return; }

            System.out.println("Aktuální záznam: " + p);
            System.out.println("(Enter = ponechat stávající hodnotu)");
            System.out.print("Název [" + p.getNazev() + "]: ");
            String nazev = scanner.nextLine().trim();
            System.out.print("Popis [" + orEmpty(p.getPopis()) + "]: ");
            String popis = scanner.nextLine().trim();

            boolean ok = projectManager.updateProject(id,
                    nazev.isEmpty() ? p.getNazev() : nazev,
                    popis.isEmpty() ? p.getPopis() : popis);
            System.out.println(ok ? "Projekt upraven." : "Úprava se nezdařila.");
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    private void deleteProject() {
        listProjects();
        System.out.print("\nZadejte ID projektu ke smazání (smaže i jeho úkoly): ");
        int id = readInt();
        if (id < 0) return;
        System.out.print("Opravdu smazat? (a/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("a")) { System.out.println("Zrušeno."); return; }
        try {
            boolean ok = projectManager.deleteProject(id);
            System.out.println(ok ? "Projekt (a jeho úkoly) smazán." : "Projekt nenalezen.");
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Úkoly
    // -------------------------------------------------------------------------

    private void listTasks() {
        listProjects();
        System.out.print("\nZadejte ID projektu: ");
        int pid = readInt();
        if (pid < 0) return;
        try {
            Project p = projectManager.getProjectById(pid);
            if (p == null) { System.out.println("Projekt nenalezen."); return; }
            List<Task> tasks = projectManager.getTasksForProject(pid);
            System.out.println("\n--- Projekt: " + p.getNazev() + " ---");
            if (tasks.isEmpty()) { System.out.println("  Žádné úkoly."); return; }
            for (Task t : tasks) System.out.println(t);
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    private void addTask() {
        listProjects();
        System.out.print("\nZadejte ID projektu: ");
        int pid = readInt();
        if (pid < 0) return;

        System.out.println("\n--- Přidat úkol ---");
        System.out.print("Název úkolu: ");
        String nazev = scanner.nextLine().trim();
        System.out.print("Popis (Enter = přeskočit): ");
        String popis = scanner.nextLine().trim();

        if (nazev.isEmpty()) { System.out.println("Název je povinný."); return; }

        try {
            int id = projectManager.addTask(pid, null, nazev, popis.isEmpty() ? null : popis);
            System.out.println("Úkol přidán s ID: " + id + " (pracovník zatím nepřiřazen).");
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    private void assignEmployee() {
        listProjects();
        System.out.print("\nZadejte ID projektu: ");
        int pid = readInt();
        if (pid < 0) return;

        try {
            List<Task> tasks = projectManager.getTasksForProject(pid);
            if (tasks.isEmpty()) { System.out.println("Projekt nemá žádné úkoly."); return; }
            System.out.println("Úkoly projektu:");
            for (Task t : tasks) System.out.println(t);

            System.out.print("Zadejte ID úkolu: ");
            int taskId = readInt();
            if (taskId < 0) return;

            // Zobraz seznam pracovníků
            List<Employee> employees = employeeManager.getAll();
            if (employees.isEmpty()) { System.out.println("Žádní pracovníci v systému."); return; }
            System.out.println("Dostupní pracovníci:");
            for (Employee e : employees) System.out.println(e);

            System.out.print("Zadejte ID pracovníka (0 = odebrat přiřazení): ");
            int eid = readInt();
            if (eid < 0) return;

            boolean ok;
            if (eid == 0) {
                ok = projectManager.unassignEmployee(taskId);
                System.out.println(ok ? "Přiřazení odebráno." : "Úkol nenalezen.");
            } else {
                ok = projectManager.assignEmployee(taskId, eid);
                System.out.println(ok ? "Pracovník přiřazen k úkolu." : "Úkol nenalezen.");
            }
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    private void deleteTask() {
        listProjects();
        System.out.print("\nZadejte ID projektu: ");
        int pid = readInt();
        if (pid < 0) return;

        try {
            List<Task> tasks = projectManager.getTasksForProject(pid);
            if (tasks.isEmpty()) { System.out.println("Projekt nemá žádné úkoly."); return; }
            System.out.println("Úkoly projektu:");
            for (Task t : tasks) System.out.println(t);

            System.out.print("Zadejte ID úkolu ke smazání: ");
            int taskId = readInt();
            if (taskId < 0) return;
            System.out.print("Opravdu smazat? (a/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("a")) { System.out.println("Zrušeno."); return; }

            boolean ok = projectManager.deleteTask(taskId);
            System.out.println(ok ? "Úkol smazán." : "Úkol nenalezen.");
        } catch (SQLException e) {
            System.err.println("Chyba: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Neplatné číslo.");
            return -1;
        }
    }

    private String orEmpty(String s) {
        return s != null ? s : "";
    }
}
