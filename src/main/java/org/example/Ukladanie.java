package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

// príkazy uloz a nahraj, hra sa ukladá do súboru ulozene/<nazov>.txt
public class Ukladanie {

    public static void uloz(Svet svet, String nazov) throws ExceptionChyba {
        if (!dobryNazov(nazov)) {
            throw new ExceptionChyba("Zadaj názov hry z písmen a číslic, napr. uloz hra1.");
        }
        new File("ulozene").mkdir(); // ak priečinok už existuje, nič sa nestane

        Map<String, String> kdeJePredmet = svet.getPredmety().getKdeJePredmet();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(subor(nazov), StandardCharsets.UTF_8))) {
            w.write("KDE;" + svet.getKde() + "\n");
            for (String id : kdeJePredmet.keySet()) {
                w.write("PREDMET;" + id + ";" + kdeJePredmet.get(id) + "\n");
            }
            for (String prechod : svet.getOdomknute()) {
                w.write("ODOMKNUTE;" + prechod + "\n");
            }
            for (String id : svet.getPostavy().poVymene()) {
                w.write("VYMENA;" + id + "\n");
            }
        } catch (IOException e) {
            throw new ExceptionChyba("Hru sa nepodarilo uložiť.");
        }
    }

    // svet musí byť nový (východiskový), jeho stav sa prepíše uloženým stavom
    public static void nahraj(Svet svet, String nazov) throws ExceptionChyba {
        if (!dobryNazov(nazov) || !subor(nazov).exists()) {
            throw new ExceptionChyba("Uložená hra neexistuje.");
        }
        try (BufferedReader r = new BufferedReader(new FileReader(subor(nazov), StandardCharsets.UTF_8))) {
            String kde = null;
            String riadok;
            while ((riadok = r.readLine()) != null) {
                String[] p = riadok.split(";");
                if (p[0].equals("KDE")) {
                    kde = p[1];
                } else if (p[0].equals("PREDMET")) {
                    svet.setKdeJePredmet(p[1], p[2]);
                } else if (p[0].equals("ODOMKNUTE")) {
                    svet.odomkniDvere(p[1], p[2]);
                } else if (p[0].equals("VYMENA")) {
                    svet.getPostavy().oznacVymenu(p[1]);
                }
            }
            svet.setKde(kde);
        } catch (IOException | RuntimeException e) {
            throw new ExceptionChyba("Uložená hra je poškodená.");
        }
    }

    private static File subor(String nazov) {
        return new File("ulozene", nazov + ".txt");
    }

    // názov hry je aj názov súboru, preto len písmená, číslice, - a _
    private static boolean dobryNazov(String nazov) {
        return nazov.matches("[a-z0-9_-]+");
    }
}
