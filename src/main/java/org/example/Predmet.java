package org.example;

// predmet, ktorý sa dá zobrať, alebo objekt (napr. dvere), ktorý sa zobrať nedá
public class Predmet {
    private final String nazov;
    private final String popis;
    private final boolean zobratelny;
    private final String nazov4;

    public Predmet(String nazov, String popis, boolean zobratelny, String nazov4) {
        this.nazov = nazov;
        this.popis = popis;
        this.zobratelny = zobratelny;
        this.nazov4 = nazov4;
    }

    public String getNazov() {
        return nazov;
    }

    public String getNazov4() {
        return nazov4;
    }

    public String getPopis() {
        return popis;
    }

    public boolean isZobratelny() {
        return zobratelny;
    }
}
