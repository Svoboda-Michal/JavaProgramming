package org.example.postavy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Postavy ve hře a rozhovor s nimi.
 */
public class Postavy {

    private final Map<String, Postava> postavy = new HashMap<>(); // id -> postava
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
    }

    /**
     * @param p řádek POSTAVA ze svet.txt
     */
    public void pridaj(String[] p) {
        postavy.put(p[1], new Postava(p)); // [1] id
    }

    /**
     * @return id postav, které už dostaly, co chtěly (kvůli ukládání hry)
     */
    public List<String> poVymene() {
        return postavy.keySet().stream()
                .filter(id -> postavy.get(id).isPoVymene())
                .toList();
    }

    /**
     * @param id postava, která už dostala, co chtěla (při nahrání hry)
     */
    public void oznacVymenu(String id) {
        postavy.get(id).setPoVymene(true);
    }

    /**
     * @param kde lokace
     * @return jména postav v lokaci oddělená čárkou, prázdný řetězec když tam nikdo není
     */
    public String mena(String kde) {
        return postavy.values().stream()
                .filter(postava -> postava.getLokalita().equals(kde))
                .map(postava -> postava.getMeno())
                .collect(Collectors.joining(", "));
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
        Postava postava = postavy.get(arg);
        if (postava == null || !postava.getLokalita().equals(kde)) return "Nikto taký tu nie je.";
        if (postava.getKedyVetaPo().equals("VYMENA") && postava.isPoVymene()) {
            return postava.getMeno() + ": „" + postava.getVetaPo() + "“";
        }
        if ("INVENTAR".equals(kdeJePredmet.get(postava.getKedyVetaPo()))) {
            return postava.getMeno() + ": „" + postava.getVetaPo() + "“";
        }
        return postava.getMeno() + ": „" + postava.getVetaPred() + "“";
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
        Postava postava = postavy.get(id);
        if (postava == null || !postava.getLokalita().equals(kde)) return "Nikto taký tu nie je.";
        if (!postava.getChce().equals(predmet)) return "Toto nechcem.";
        kdeJePredmet.put(predmet, "-");
        kdeJePredmet.put(postava.getOdmena(), "INVENTAR");
        postava.setPoVymene(true);
        return postava.getTextVymeny();
    }
}
