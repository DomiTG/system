package com.system.model;

/**
 * Project – model reprezentující projekt.
 */
public class Project {

    private int id;
    private String nazev;  // název projektu
    private String popis;  // stručný popis

    public Project() {}

    public Project(int id, String nazev, String popis) {
        this.id = id;
        this.nazev = nazev;
        this.popis = popis;
    }

    // Gettery a settery -------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNazev() { return nazev; }
    public void setNazev(String nazev) { this.nazev = nazev; }

    public String getPopis() { return popis; }
    public void setPopis(String popis) { this.popis = popis; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Popis: %s", id, nazev,
                popis != null ? popis : "-");
    }
}
