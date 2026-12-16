package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class Predmety {
    private static final String INVENTAR = "inventar";

    public static final Map<String, String> poloha = new HashMap<>();
    private static final Map<String, Predmet> predmety = new LinkedHashMap<>();
    private static final List<Pouzitie> pouzitia = new ArrayList<>();

    private record Predmet(String nazov, String nazov4, boolean zobratelny, String popis) {}

    private record Pouzitie(String predmet, String ciel, String lokalita,
                            String odkial, String kam, String text) {}

    static void vynuluj() {
        poloha.clear();
        predmety.clear();
        pouzitia.clear();
    }

    static void nacitajRiadok(String[] p) {
        if (p.length != 7) {
            throw new IllegalArgumentException();
        }
        switch (p[0]) {
            case "PREDMET" -> {
                boolean zobratelny = switch (p[5]) {
                    case "PREDMET" -> true;
                    case "OBJEKT" -> false;
                    default -> throw new IllegalArgumentException();
                };
                predmety.put(p[1], new Predmet(p[2], p[3], zobratelny, p[6]));
                poloha.put(p[1], p[4]);
            }
            case "POUZITIE" -> pouzitia.add(new Pouzitie(p[1], p[2], p[3], p[4], p[5], p[6]));
            default -> throw new IllegalArgumentException();
        }
    }

    public static String najdi(String text) {
        if (text == null) {
            return null;
        }
        String hladany = Hra.uprav(text.strip());
        if (predmety.containsKey(hladany)) {
            return hladany;
        }
        for (var zaznam : predmety.entrySet()) {
            if (hladany.equals(Hra.uprav(zaznam.getValue().nazov()))) {
                return zaznam.getKey();
            }
        }
        return null;
    }

    public static boolean ma(String id) {
        return id != null && INVENTAR.equals(poloha.get(id));
    }

    public static String nazov4(String id) {
        Predmet predmet = predmety.get(id);
        return predmet == null ? null : predmet.nazov4();
    }

    static String zoznam(String kde) {
        if (kde == null || kde.equals("-")) {
            return "";
        }
        StringJoiner nazvy = new StringJoiner(", ");
        for (var zaznam : predmety.entrySet()) {
            Predmet predmet = zaznam.getValue();
            if (predmet.zobratelny() && kde.equals(poloha.get(zaznam.getKey()))) {
                nazvy.add(predmet.nazov());
            }
        }
        return nazvy.toString();
    }

    static void vezmi(String arg) throws Hra.ExceptionChyba {
        String id = najdi(arg);
        if (!Hra.kde.equals(poloha.get(id))) {
            throw new Hra.ExceptionChyba("Nič také tu nie je.");
        }
        if (!predmety.get(id).zobratelny()) {
            throw new Hra.ExceptionChyba("To si nezoberieš.");
        }
        poloha.put(id, INVENTAR);
        System.out.println("Zobral si " + nazov4(id) + ".");
    }

    static void poloz(String arg) throws Hra.ExceptionChyba {
        String id = najdi(arg);
        if (!ma(id)) {
            throw new Hra.ExceptionChyba("Nič také pri sebe nemáš.");
        }
        poloha.put(id, Hra.kde);
        System.out.println("Položil si " + nazov4(id) + ".");
    }

    static void inventar() {
        String nazvy = zoznam(INVENTAR);
        if (nazvy.isEmpty()) {
            System.out.println("Nemáš pri sebe nič.");
        } else {
            System.out.println("Máš pri sebe: " + nazvy);
        }
    }

    static void preskumaj(String arg) throws Hra.ExceptionChyba {
        if (arg.isBlank()) {
            Hra.vypis();
            return;
        }
        String id = najdi(arg);
        if (!Hra.kde.equals(poloha.get(id)) && !ma(id)) {
            throw new Hra.ExceptionChyba("Nič také tu nie je.");
        }
        System.out.println(predmety.get(id).popis());
    }

    static void pouzi(String arg) throws Hra.ExceptionChyba {
        String text = arg.strip().replaceAll("\\s+", " ");
        int medzera = text.lastIndexOf(' ');
        String predmet = najdi(medzera < 0 ? text : text.substring(0, medzera));
        if (!ma(predmet)) {
            throw new Hra.ExceptionChyba("Nič také pri sebe nemáš.");
        }
        if (medzera >= 0) {
            String zadanyCiel = text.substring(medzera + 1);
            String idCiela = najdi(zadanyCiel);
            String ciel = idCiela == null ? zadanyCiel : idCiela;
            for (Pouzitie pouzitie : pouzitia) {
                if (predmet.equals(pouzitie.predmet()) && ciel.equals(pouzitie.ciel())
                        && Hra.kde.equals(pouzitie.lokalita())) {
                    Hra.odomkni(pouzitie.odkial(), pouzitie.kam());
                    System.out.println(pouzitie.text());
                    return;
                }
            }
        }
        throw new Hra.ExceptionChyba("To nejde.");
    }
}
