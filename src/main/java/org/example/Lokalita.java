package org.example;

import java.util.*;

// jedna lokalita na mape a východy z nej
public class Lokalita {
    private final String nazov;
    private final String popis;
    private final String nazovVychodu;
    private final Map<String, Prechod> vychody = new LinkedHashMap<>(); // id cieľa -> prechod

    public Lokalita(String nazov, String popis, String nazovVychodu) {
        this.nazov = nazov;
        this.popis = popis;
        this.nazovVychodu = nazovVychodu;
    }

    public String getNazov() {
        return nazov;
    }

    public String getPopis() {
        return popis;
    }

    public String getNazovVychodu() {
        return nazovVychodu;
    }

    public void pridajVychod(Prechod prechod) {
        vychody.put(prechod.getKam(), prechod);
    }

    // null, keď sa tam odtiaľto nedá ísť
    public Prechod getVychod(String kam) {
        return vychody.get(kam);
    }

    public Collection<Prechod> getVychody() {
        return vychody.values();
    }
}
