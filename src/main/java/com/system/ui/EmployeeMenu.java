package com.system.ui;

import com.system.manager.EmployeeManager;
import com.system.model.Employee;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * EmployeeMenu – terminálové menu pro správu pracovníků.
 */
public class EmployeeMenu {

    private final EmployeeManager manager = new EmployeeManager();
    private final Scanner scanner;

    public EmployeeMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Hlavní smyčka menu pracovníků. */
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== EVIDENCE PRACOVNÍKŮ ==========");
            System.out.println("1. Zobrazit všechny pracovníky");
            System.out.println("2. Přidat pracovníka");
            System.out.println("3. Upravit pracovníka");
            System.out.println("4. Smazat pracovníka");
            System.out.println("0. Zpět do hlavního menu");
            System.out.print("Volba: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listAll();
                case "2" -> addEmployee();
                case "3" -> editEmployee();
                case "4" -> deleteEmployee();
                case "0" -> running = false;
                default  -> System.out.println("Neplatná volba, zkuste znovu.");
            }
        }
    }

    // -------------------------------------------------------------------------

    private void listAll() {
        try {
            List<Employee> employees = manager.getAll();
            if (employees.isEmpty()) {
                System.out.println("Žádní pracovníci nenalezeni.");
                return;
            }
            System.out.println("\n--- Seznam pracovníků ---");
            for (Employee e : employees) {
                System.out.println(e);
            }
        } catch (SQLException e) {
            System.err.println("Chyba při načítání: " + e.getMessage());
        }
    }

    private void addEmployee() {
        System.out.println("\n--- Přidat pracovníka ---");
        System.out.print("Křestní jméno: ");
        String jmeno = scanner.nextLine().trim();
        System.out.print("Příjmení: ");
        String prijmeni = scanner.nextLine().trim();
        System.out.print("Pozice: ");
        String pozice = scanner.nextLine().trim();
        System.out.print("Telefon (Enter = přeskočit): ");
        String telefon = scanner.nextLine().trim();
        System.out.print("E-mail (Enter = přeskočit): ");
        String email = scanner.nextLine().trim();

        if (jmeno.isEmpty() || prijmeni.isEmpty() || pozice.isEmpty()) {
            System.out.println("Jméno, příjmení a pozice jsou povinné.");
            return;
        }

        try {
            int id = manager.add(jmeno, prijmeni, pozice,
                    telefon.isEmpty() ? null : telefon,
                    email.isEmpty()   ? null : email);
            System.out.println("Pracovník přidán s ID: " + id);
        } catch (SQLException e) {
            System.err.println("Chyba při přidávání: " + e.getMessage());
        }
    }

    private void editEmployee() {
        listAll();
        System.out.print("\nZadejte ID pracovníka k úpravě: ");
        int id = readInt();
        if (id < 0) return;

        try {
            Employee emp = manager.getById(id);
            if (emp == null) { System.out.println("Pracovník nenalezen."); return; }

            System.out.println("Aktuální záznam: " + emp);
            System.out.println("(Enter = ponechat stávající hodnotu)");

            System.out.print("Křestní jméno [" + emp.getJmeno() + "]: ");
            String jmeno = scanner.nextLine().trim();
            System.out.print("Příjmení [" + emp.getPrijmeni() + "]: ");
            String prijmeni = scanner.nextLine().trim();
            System.out.print("Pozice [" + emp.getPozice() + "]: ");
            String pozice = scanner.nextLine().trim();
            System.out.print("Telefon [" + orEmpty(emp.getTelefon()) + "]: ");
            String telefon = scanner.nextLine().trim();
            System.out.print("E-mail [" + orEmpty(emp.getEmail()) + "]: ");
            String email = scanner.nextLine().trim();

            boolean ok = manager.update(id,
                    jmeno.isEmpty()    ? emp.getJmeno()    : jmeno,
                    prijmeni.isEmpty() ? emp.getPrijmeni() : prijmeni,
                    pozice.isEmpty()   ? emp.getPozice()   : pozice,
                    telefon.isEmpty()  ? emp.getTelefon()  : telefon,
                    email.isEmpty()    ? emp.getEmail()    : email);
            System.out.println(ok ? "Pracovník upraven." : "Úprava se nezdařila.");
        } catch (SQLException e) {
            System.err.println("Chyba při úpravě: " + e.getMessage());
        }
    }

    private void deleteEmployee() {
        listAll();
        System.out.print("\nZadejte ID pracovníka ke smazání: ");
        int id = readInt();
        if (id < 0) return;
        System.out.print("Opravdu smazat? (a/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("a")) { System.out.println("Zrušeno."); return; }
        try {
            boolean ok = manager.delete(id);
            System.out.println(ok ? "Pracovník smazán." : "Pracovník nenalezen.");
        } catch (SQLException e) {
            System.err.println("Chyba při mazání: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------

    /** Přečte celé číslo ze stdin; vrátí -1 při chybě. */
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
