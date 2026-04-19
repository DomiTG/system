package com.system.model;

/**
 * InventoryItem – model reprezentující skladovou položku.
 */
public class InventoryItem {

    private int id;
    private String nazev;     // název položky
    private String kod;       // unikátní kód
    private int mnozstvi;     // množství na skladě
    private String umisteni;  // umístění ve skladu
    private double cena;      // cena za kus

    public InventoryItem() {}

    public InventoryItem(int id, String nazev, String kod, int mnozstvi,
                         String umisteni, double cena) {
        this.id = id;
        this.nazev = nazev;
        this.kod = kod;
        this.mnozstvi = mnozstvi;
        this.umisteni = umisteni;
        this.cena = cena;
    }

    // Gettery a settery -------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNazev() { return nazev; }
    public void setNazev(String nazev) { this.nazev = nazev; }

    public String getKod() { return kod; }
    public void setKod(String kod) { this.kod = kod; }

    public int getMnozstvi() { return mnozstvi; }
    public void setMnozstvi(int mnozstvi) { this.mnozstvi = mnozstvi; }

    public String getUmisteni() { return umisteni; }
    public void setUmisteni(String umisteni) { this.umisteni = umisteni; }

    public double getCena() { return cena; }
    public void setCena(double cena) { this.cena = cena; }

    @Override
    public String toString() {
        return String.format("[%d] %s (Kód: %s) | Množství: %d ks | Umístění: %s | Cena: %.2f Kč",
                id, nazev, kod, mnozstvi,
                umisteni != null ? umisteni : "-",
                cena);
    }
}
