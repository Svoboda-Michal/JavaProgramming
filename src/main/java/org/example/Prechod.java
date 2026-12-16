package org.example;

// východ z lokality do inej lokality
public class Prechod {
    private final String kam;
    private TypPrechodu typ;
    private String potrebnyPredmet;
    private String textKedHoNemas;
    private String textKedHoMas;

    public Prechod(String kam, TypPrechodu typ) {
        this.kam = kam;
        this.typ = typ;
    }

    public String getKam() {
        return kam;
    }

    public TypPrechodu getTyp() {
        return typ;
    }

    public void setTyp(TypPrechodu typ) {
        this.typ = typ;
    }

    public String getPotrebnyPredmet() {
        return potrebnyPredmet;
    }

    public String getTextKedHoNemas() {
        return textKedHoNemas;
    }

    public String getTextKedHoMas() {
        return textKedHoMas;
    }

    // napr. turniket: pustí len s kartou
    public void setPodmienka(String potrebnyPredmet, String textKedHoNemas, String textKedHoMas) {
        this.potrebnyPredmet = potrebnyPredmet;
        this.textKedHoNemas = textKedHoNemas;
        this.textKedHoMas = textKedHoMas;
    }
}
