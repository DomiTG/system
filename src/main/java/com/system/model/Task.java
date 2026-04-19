package com.system.model;

/**
 * Task – model reprezentující úkol v rámci projektu.
 */
public class Task {

    private int id;
    private int projectId;      // ID projektu
    private Integer employeeId; // ID přiřazeného pracovníka (může být null)
    private String nazev;       // název úkolu
    private String popis;       // popis úkolu

    // Rozšiřující pole (plníme při JOIN dotazu, nejsou v DB)
    private String employeeName;  // zobrazovací jméno pracovníka

    public Task() {}

    public Task(int id, int projectId, Integer employeeId,
                String nazev, String popis) {
        this.id = id;
        this.projectId = projectId;
        this.employeeId = employeeId;
        this.nazev = nazev;
        this.popis = popis;
    }

    // Gettery a settery -------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public Integer getEmployeeId() { return employeeId; }
    public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }

    public String getNazev() { return nazev; }
    public void setNazev(String nazev) { this.nazev = nazev; }

    public String getPopis() { return popis; }
    public void setPopis(String popis) { this.popis = popis; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    @Override
    public String toString() {
        String pracovnik = employeeName != null ? employeeName : "nepřiřazen";
        return String.format("  Úkol [%d] %s | Popis: %s | Pracovník: %s",
                id, nazev,
                popis != null ? popis : "-",
                pracovnik);
    }
}
