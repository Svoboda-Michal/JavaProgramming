package org.example;

// predmet, ktorý sa dá zobrať, alebo objekt (napr. dvere), ktorý sa zobrať nedá
public class Predmet {
    private final String nazov;
    private final String popis;
    private final boolean zobratelny;

    public Predmet(String nazov, String popis, boolean zobratelny) {
        this.nazov = nazov;
        this.popis = popis;
        this.zobratelny = zobratelny;
    }

    public String getNazov() {
        return nazov;
    }

    public String getPopis() {
        return popis;
    }

    public boolean isZobratelny() {
        return zobratelny;
    }
}
