package com.system;

import com.system.ui.EmployeeMenu;
import com.system.ui.InventoryMenu;
import com.system.ui.ProjectMenu;

import java.util.Scanner;

/**
 * Main – vstupní bod aplikace.
 *
 * Spuštění:
 *   java -jar enterprise-system-1.0.jar
 */
public class Main {

    public static void main(String[] args) {
        // 1. Inicializujeme databázi (vytvoříme tabulky, pokud neexistují)
        Database.initialize();

        // 2. Jeden sdílený Scanner pro celou aplikaci
        Scanner scanner = new Scanner(System.in);

        // 3. Vytvoříme instance menu modulů
        EmployeeMenu employeeMenu = new EmployeeMenu(scanner);
        InventoryMenu inventoryMenu = new InventoryMenu(scanner);
        ProjectMenu projectMenu = new ProjectMenu(scanner);

        // 4. Hlavní smyčka
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║  PODNIKOVÝ INFORMAČNÍ SYSTÉM     ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. Evidence pracovníků          ║");
            System.out.println("║  2. Správa zásob                 ║");
            System.out.println("║  3. Správa projektů              ║");
            System.out.println("║  0. Ukončit                      ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Volba: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> employeeMenu.show();
                case "2" -> inventoryMenu.show();
                case "3" -> projectMenu.show();
                case "0" -> {
                    System.out.println("Nashledanou!");
                    running = false;
                }
                default -> System.out.println("Neplatná volba, zkuste znovu.");
            }
        }

        scanner.close();
    }
}
