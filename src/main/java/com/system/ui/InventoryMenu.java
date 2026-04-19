package com.system.ui;

import com.system.manager.InventoryManager;
import com.system.model.InventoryItem;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * InventoryMenu – terminálové menu pro správu zásob.
 */
public class InventoryMenu {

    private final InventoryManager manager = new InventoryManager();
    private final Scanner scanner;

    public InventoryMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Hlavní smyčka menu skladu. */
    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== SPRÁVA ZÁSOB ==========");
            System.out.println("1. Zobrazit všechny položky");
            System.out.println("2. Přidat položku");
            System.out.println("3. Upravit položku");
            System.out.println("4. Smazat položku");
            System.out.println("0. Zpět do hlavního menu");
            System.out.print("Volba: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listAll();
                case "2" -> addItem();
                case "3" -> editItem();
                case "4" -> deleteItem();
                case "0" -> running = false;
                default  -> System.out.println("Neplatná volba, zkuste znovu.");
            }
        }
    }

    // -------------------------------------------------------------------------

    private void listAll() {
        try {
            List<InventoryItem> items = manager.getAll();
            if (items.isEmpty()) {
                System.out.println("Sklad je prázdný.");
                return;
            }
            System.out.println("\n--- Skladové položky ---");
            for (InventoryItem item : items) {
                System.out.println(item);
            }
        } catch (SQLException e) {
            System.err.println("Chyba při načítání: " + e.getMessage());
        }
    }

    private void addItem() {
        System.out.println("\n--- Přidat položku ---");
        System.out.print("Název: ");
        String nazev = scanner.nextLine().trim();
        System.out.print("Unikátní kód: ");
        String kod = scanner.nextLine().trim();
        System.out.print("Množství (ks): ");
        int mnozstvi = readInt();
        if (mnozstvi < 0) return;
        System.out.print("Umístění ve skladu (Enter = přeskočit): ");
        String umisteni = scanner.nextLine().trim();
        System.out.print("Cena za kus (Kč): ");
        double cena = readDouble();
        if (cena < 0) return;

        if (nazev.isEmpty() || kod.isEmpty()) {
            System.out.println("Název a kód jsou povinné.");
            return;
        }

        try {
            int id = manager.add(nazev, kod, mnozstvi,
                    umisteni.isEmpty() ? null : umisteni, cena);
            System.out.println("Položka přidána s ID: " + id);
        } catch (SQLException e) {
            System.err.println("Chyba při přidávání: " + e.getMessage());
        }
    }

    private void editItem() {
        listAll();
        System.out.print("\nZadejte ID položky k úpravě: ");
        int id = readInt();
        if (id < 0) return;

        try {
            InventoryItem item = manager.getById(id);
            if (item == null) { System.out.println("Položka nenalezena."); return; }

            System.out.println("Aktuální záznam: " + item);
            System.out.println("(Enter = ponechat stávající hodnotu)");

            System.out.print("Název [" + item.getNazev() + "]: ");
            String nazev = scanner.nextLine().trim();
            System.out.print("Kód [" + item.getKod() + "]: ");
            String kod = scanner.nextLine().trim();
            System.out.print("Množství [" + item.getMnozstvi() + "]: ");
            String mnStr = scanner.nextLine().trim();
            System.out.print("Umístění [" + orEmpty(item.getUmisteni()) + "]: ");
            String umisteni = scanner.nextLine().trim();
            System.out.print("Cena [" + item.getCena() + "]: ");
            String cenaStr = scanner.nextLine().trim();

            int mnozstvi = mnStr.isEmpty() ? item.getMnozstvi() : Integer.parseInt(mnStr);
            double cena  = cenaStr.isEmpty() ? item.getCena() : Double.parseDouble(cenaStr);

            boolean ok = manager.update(id,
                    nazev.isEmpty()    ? item.getNazev()    : nazev,
                    kod.isEmpty()      ? item.getKod()      : kod,
                    mnozstvi,
                    umisteni.isEmpty() ? item.getUmisteni() : umisteni,
                    cena);
            System.out.println(ok ? "Položka upravena." : "Úprava se nezdařila.");
        } catch (NumberFormatException e) {
            System.out.println("Neplatná hodnota čísla.");
        } catch (SQLException e) {
            System.err.println("Chyba při úpravě: " + e.getMessage());
        }
    }

    private void deleteItem() {
        listAll();
        System.out.print("\nZadejte ID položky ke smazání: ");
        int id = readInt();
        if (id < 0) return;
        System.out.print("Opravdu smazat? (a/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("a")) { System.out.println("Zrušeno."); return; }
        try {
            boolean ok = manager.delete(id);
            System.out.println(ok ? "Položka smazána." : "Položka nenalezena.");
        } catch (SQLException e) {
            System.err.println("Chyba při mazání: " + e.getMessage());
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

    private double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Neplatná hodnota.");
            return -1;
        }
    }

    private String orEmpty(String s) {
        return s != null ? s : "";
    }
}
