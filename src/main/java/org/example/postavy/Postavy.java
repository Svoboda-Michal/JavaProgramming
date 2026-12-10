package org.example.postavy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Postavy ve hře a rozhovor s nimi.
 */
public class Postavy {

    private final Map<String, String[]> postavy = new HashMap<>(); // id -> celý řádek
    private final Set<String> postavyPoVymene = new HashSet<>(); // už dostaly, co chtěly
    private final Map<String, String> kdeJePredmet; // předmět -> lokace nebo INVENTAR

    /**
     * @param kdeJePredmet kde leží předměty
     */
    public Postavy(Map<String, String> kdeJePredmet) {
        this.kdeJePredmet = kdeJePredmet;
    }

    /**
     * Smaže postavy i výměny před novou hrou.
     */
    public void vymaz() {
        postavy.clear();
        postavyPoVymene.clear();
    }

    /**
     * @param p řádek POSTAVA ze svet.txt
     */
    public void pridaj(String[] p) {
        postavy.put(p[1], p); // [1] id
    }

    /**
     * @param kde lokace
     * @return jména postav v lokaci oddělená čárkou, prázdný řetězec když tam nikdo není
     */
    public String mena(String kde) {
        StringBuilder sb = new StringBuilder();
        for (String[] postava : postavy.values()) {
            if (postava[3].equals(kde)) { // [3] lokace
                if (sb.length() > 0) sb.append(", ");
                sb.append(postava[2]); // [2] jméno
            }
        }
        return sb.toString();
    }

    /**
     * Rozhovor s postavou.
     *
     * @param kde aktuální lokace
     * @param arg id postavy
     * @return odpověď hry
     */
    public String hovor(String kde, String arg) {
        if (arg.isEmpty()) return "S kým mám hovoriť?";
        String[] postava = postavy.get(arg);
        // [2] jméno, [3] lokace, [7] kdy věta po, [8] věta před, [9] věta po
        if (postava == null || !postava[3].equals(kde)) return "Nikto taký tu nie je.";
        if (postava[7].equals("VYMENA") && postavyPoVymene.contains(arg)) {
            return postava[2] + ": " + postava[9];
        }
        if ("INVENTAR".equals(kdeJePredmet.get(postava[7]))) {
            return postava[2] + ": " + postava[9];
        }
        return postava[2] + ": " + postava[8];
    }

    /**
     * Dá předmět postavě.
     *
     * @param kde aktuální lokace
     * @param arg id předmětu a id postavy
     * @return odpověď hry
     */
    public String daj(String kde, String arg) {
        String[] slova = arg.split(" ");
        if (slova.length < 2) return "Čo a komu mám dať?";
        String predmet = slova[0];
        String id = slova[slova.length - 1]; // poslední slovo
        if (!"INVENTAR".equals(kdeJePredmet.get(predmet))) return "Nič také pri sebe nemáš.";
        String[] postava = postavy.get(id);
        // [3] lokace, [4] co chce, [5] odměna, [6] text výměny
        if (postava == null || !postava[3].equals(kde)) return "Nikto taký tu nie je.";
        if (!postava[4].equals(predmet)) return "Toto nechcem.";
        kdeJePredmet.put(predmet, "-");
        kdeJePredmet.put(postava[5], "INVENTAR");
        postavyPoVymene.add(id);
        return postava[6];
    }
}
