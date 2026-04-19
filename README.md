# Podnikový informační systém (terminálová aplikace v Javě)

Jednoduchý terminálový podnikový systém pro správu pracovníků, zásob a projektů.

---

## Popis architektury

```
src/main/java/com/system/
├── Main.java                   – vstupní bod, hlavní menu
├── Database.java               – správa SQLite připojení a inicializace tabulek
├── model/
│   ├── Employee.java           – model pracovníka
│   ├── InventoryItem.java      – model skladové položky
│   ├── Project.java            – model projektu
│   └── Task.java               – model úkolu
├── manager/
│   ├── EmployeeManager.java    – CRUD operace pro pracovníky
│   ├── InventoryManager.java   – CRUD operace pro zásoby
│   └── ProjectManager.java     – CRUD operace pro projekty a úkoly
└── ui/
    ├── EmployeeMenu.java       – terminálové menu pracovníků
    ├── InventoryMenu.java      – terminálové menu skladu
    └── ProjectMenu.java        – terminálové menu projektů
```

### Databázové schéma (SQLite, soubor `system.db`)

| Tabulka     | Sloupce                                                                      |
|-------------|------------------------------------------------------------------------------|
| `employees` | id, jmeno, prijmeni, pozice, telefon, email                                  |
| `inventory` | id, nazev, kod (UNIQUE), mnozstvi, umisteni, cena                            |
| `projects`  | id, nazev, popis                                                              |
| `tasks`     | id, project_id (FK), employee_id (FK nullable), nazev, popis                 |

---

## Použité knihovny

| Knihovna              | Verze    | Účel                          |
|-----------------------|----------|-------------------------------|
| `org.xerial:sqlite-jdbc` | 3.45.3.0 | JDBC ovladač pro SQLite   |
| Apache Maven Shade Plugin | 3.5.3 | Balení vše-v-jednom JAR   |

---

## Požadavky

- Java 14 nebo novější
- Maven 3.x (jen pro sestavení; spuštění stačí JRE)

---

## Instalace a sestavení

```bash
# Klonování repozitáře
git clone https://github.com/DomiTG/system.git
cd system

# Sestavení (vytvoří target/enterprise-system-1.0.jar)
mvn package
```

---

## Spuštění

```bash
java -jar target/enterprise-system-1.0.jar
```

Databázový soubor `system.db` se vytvoří automaticky ve složce, ze které program spouštíte.

---

## Průvodce základními funkcemi

Po spuštění se zobrazí hlavní menu:

```
╔══════════════════════════════════╗
║  PODNIKOVÝ INFORMAČNÍ SYSTÉM     ║
╠══════════════════════════════════╣
║  1. Evidence pracovníků          ║
║  2. Správa zásob                 ║
║  3. Správa projektů              ║
║  0. Ukončit                      ║
╚══════════════════════════════════╝
Volba:
```

Vyberte modul číslem a stiskněte Enter.

### 1. Evidence pracovníků
- **Zobrazit** – vypíše všechny pracovníky
- **Přidat** – zadáte jméno, příjmení, pozici, telefon a e-mail
- **Upravit** – vyberete pracovníka podle ID a změníte požadované pole (Enter = ponechat)
- **Smazat** – vyberete pracovníka podle ID a potvrdíte smazání

### 2. Správa zásob
- **Zobrazit** – vypíše všechny skladové položky s cenou a množstvím
- **Přidat** – zadáte název, unikátní kód, množství, umístění a cenu
- **Upravit** – vyberete položku podle ID a změníte požadované pole
- **Smazat** – vyberete položku podle ID a potvrdíte smazání

### 3. Správa projektů
- **Zobrazit projekty** – vypíše všechny projekty
- **Přidat projekt** – zadáte název a popis
- **Upravit / Smazat projekt** – výběr podle ID (smazání projektu odstraní i jeho úkoly)
- **Zobrazit úkoly** – vypíše úkoly zvoleného projektu včetně přiřazených pracovníků
- **Přidat úkol** – přidá úkol do projektu
- **Přiřadit pracovníka k úkolu** – propojí úkol s pracovníkem (0 = odebrat přiřazení)
- **Smazat úkol** – výběr podle ID úkolu
