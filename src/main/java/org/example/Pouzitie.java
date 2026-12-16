package org.example;

// čo sa stane, keď hráč použije predmet na cieľ, napr. kľúč na dvere
public class Pouzitie {
    private final String predmet;
    private final String ciel;
    private final String lokalita;
    private final String efekt;
    private final String odkial;
    private final String kam;
    private final String text;

    // p = POUZITIE;predmet;ciel;lokalita;efekt;odkial;kam;text
    public Pouzitie(String[] p) {
        this.predmet = p[1];
        this.ciel = p[2];
        this.lokalita = p[3];
        this.efekt = p[4];
        this.odkial = p[5];
        this.kam = p[6];
        this.text = p[7];
    }

    public boolean sedi(String predmet, String ciel, String lokalita) {
        return this.predmet.equals(predmet) && this.ciel.equals(ciel) && this.lokalita.equals(lokalita);
    }

    public String getEfekt() {
        return efekt;
    }

    public String getOdkial() {
        return odkial;
    }

    public String getKam() {
        return kam;
    }

    public String getText() {
        return text;
    }
}
