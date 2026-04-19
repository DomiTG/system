package com.system.model;

/**
 * Employee – model reprezentující pracovníka.
 */
public class Employee {

    private int id;
    private String jmeno;     // křestní jméno
    private String prijmeni;  // příjmení
    private String pozice;    // pracovní pozice
    private String telefon;
    private String email;

    public Employee() {}

    public Employee(int id, String jmeno, String prijmeni, String pozice,
                    String telefon, String email) {
        this.id = id;
        this.jmeno = jmeno;
        this.prijmeni = prijmeni;
        this.pozice = pozice;
        this.telefon = telefon;
        this.email = email;
    }

    // Gettery a settery -------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJmeno() { return jmeno; }
    public void setJmeno(String jmeno) { this.jmeno = jmeno; }

    public String getPrijmeni() { return prijmeni; }
    public void setPrijmeni(String prijmeni) { this.prijmeni = prijmeni; }

    public String getPozice() { return pozice; }
    public void setPozice(String pozice) { this.pozice = pozice; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s | Pozice: %s | Tel: %s | Email: %s",
                id, jmeno, prijmeni, pozice,
                telefon != null ? telefon : "-",
                email   != null ? email   : "-");
    }
}
