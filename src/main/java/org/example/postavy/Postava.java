package org.example.postavy;

/**
 * Jedna postava ve hře.
 */
public class Postava {

    private final String meno;
    private final String lokalita;
    private final String chce; // id předmětu, "-" když nechce nic
    private final String odmena;
    private final String textVymeny;
    private final String kedyVetaPo; // VYMENA nebo id předmětu
    private final String vetaPred;
    private final String vetaPo;
    private boolean poVymene = false; // už dostala, co chtěla

    /**
     * @param p řádek POSTAVA ze svet.txt
     */
    public Postava(String[] p) {
        this.meno = p[2];
        this.lokalita = p[3];
        this.chce = p[4];
        this.odmena = p[5];
        this.textVymeny = p[6];
        this.kedyVetaPo = p[7];
        this.vetaPred = p[8];
        this.vetaPo = p[9];
    }

    public String getMeno() {
        return meno;
    }

    public String getLokalita() {
        return lokalita;
    }

    public String getChce() {
        return chce;
    }

    public String getOdmena() {
        return odmena;
    }

    public String getTextVymeny() {
        return textVymeny;
    }

    public String getKedyVetaPo() {
        return kedyVetaPo;
    }

    public String getVetaPred() {
        return vetaPred;
    }

    public String getVetaPo() {
        return vetaPo;
    }

    public boolean isPoVymene() {
        return poVymene;
    }

    public void setPoVymene(boolean poVymene) {
        this.poVymene = poVymene;
    }
}
