package org.example;

import org.example.postavy.Postavy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Hra {
    //ARTEM
    enum TypPrechodu { VOLNY, ZAMKNUTY, PREDMET }

    static final String START = "izba";
    static final String CIEL = "von";
    private static final String INVENTAR = "INVENTAR";

    static class ExceptionChyba extends Exception {
        ExceptionChyba(String sprava) { super(sprava); }
    }

    // id lokality -> {nazov, popis, nazovVychodu}
    static Map<String, String[]> lokality = new HashMap<>();
    static Map<String, Map<String, TypPrechodu>> vychody = new HashMap<>();
    // kluc textu (nazov, uvod, vyhra, pomoc) -> text
    static Map<String, String> texty = new HashMap<>();
    // "odkial>kam" -> {potrebnyPredmet, textKedHoNemas, textKedHoMas}, len pre prechody typu PREDMET
    static Map<String, String[]> podmienkyPrechodov = new HashMap<>();
    // cele riadky POUZITIE zo svet.txt (p[1] = predmet, p[2] = ciel, p[3] = lokalita, ...)
    static List<String[]> pouzitia = new ArrayList<>();

    private record Predmet(String nazov, String popis, boolean zobratelny) {}

    private static final Map<String, Predmet> predmety = new HashMap<>();
    private static final Map<String, String> kdeJePredmet = new LinkedHashMap<>();
    static final Postavy postavy = new Postavy(kdeJePredmet);

    static void nacitaj(String subor) throws ExceptionChyba {
        lokality.clear();
        vychody.clear();
        texty.clear();
        podmienkyPrechodov.clear();
        pouzitia.clear();
        postavy.vymaz();
        predmety.clear();
        kdeJePredmet.clear();
        try (BufferedReader r = new BufferedReader(new FileReader(subor, StandardCharsets.UTF_8))) {
            String riadok;
            while ((riadok = r.readLine()) != null) {
                if (riadok.isBlank() || riadok.startsWith("#")) continue;
                String[] p = riadok.split(";");
                if (p[0].equals("LOKALITA")) {
                    lokality.put(p[1], new String[]{p[2], p[3], p[4]});
                    vychody.put(p[1], new LinkedHashMap<>());
                } else if (p[0].equals("PRECHOD")) {
                    vychody.get(p[1]).put(p[2], TypPrechodu.valueOf(p[3]));
                    if (p[3].equals("PREDMET")) {
                        podmienkyPrechodov.put(p[1] + ">" + p[2], new String[]{p[4], p[5], p[6]});
                    }
                } else if (p[0].equals("TEXT")) {
                    texty.put(p[1], p[2]);
                } else if (p[0].equals("POUZITIE")) {
                    if (p.length != 8) throw new IllegalArgumentException();
                    pouzitia.add(p);
                } else if (p[0].equals("POSTAVA")) {
                    postavy.pridaj(p);
                } else if (p[0].equals("PREDMET")) {
                    boolean zobratelny = switch (p[5]) {
                        case "ANO" -> true;
                        case "NIE" -> false;
                        default -> throw new IllegalArgumentException();
                    };
                    predmety.put(p[1], new Predmet(p[2], p[3], zobratelny));
                    kdeJePredmet.put(p[1], p[4]);
                } else {
                    throw new IllegalArgumentException();
                }
            }
            String[] potrebneTexty = {"nazov", "uvod", "vyhra", "pomoc"};
            for (String kluc : potrebneTexty) {
                if (!texty.containsKey(kluc)) throw new ExceptionChyba("V súbore " + subor + " chýba text " + kluc + ".");
            }
        } catch (IOException e) {
            throw new ExceptionChyba("Súbor " + subor + " sa nepodarilo prečítať.");
        } catch (RuntimeException e) {
            throw new ExceptionChyba("Súbor " + subor + " má chybu vo formáte.");
        }
    }

    static void vypis(String kde) {
        System.out.println("\n" + lokality.get(kde)[0].toUpperCase() + "\n" + lokality.get(kde)[1]);
        String nazvy = nazvyZobratelnychPredmetov(kde);
        if (!nazvy.isEmpty()) System.out.println("Predmety: " + nazvy);
        String mena = postavy.mena(kde);
        if (!mena.isEmpty()) System.out.println("Postavy: " + mena);
        // vypisujú sa všetky východy, aj zamknuté (podľa zadania)
        List<String> vychodyNazvy = new ArrayList<>();
        for (String ciel : vychody.get(kde).keySet()) {
            vychodyNazvy.add(lokality.get(ciel)[2]);
        }
        System.out.println("Východy: " + String.join(", ", vychodyNazvy));
    }

    private static String nazvyZobratelnychPredmetov(String kde) {
        StringJoiner nazvy = new StringJoiner(", ");
        for (var zaznam : kdeJePredmet.entrySet()) {
            if (kde.equals(zaznam.getValue())) {
                Predmet predmet = predmety.get(zaznam.getKey());
                if (predmet.zobratelny()) nazvy.add(predmet.nazov());
            }
        }
        return nazvy.toString();
    }

    private static void vezmi(String kde, String id) {
        if (!kde.equals(kdeJePredmet.get(id))) {
            System.out.println("Nič také tu nie je.");
            return;
        }
        Predmet predmet = predmety.get(id);
        if (!predmet.zobratelny()) {
            System.out.println("To si nezoberieš.");
            return;
        }
        kdeJePredmet.put(id, INVENTAR);
        System.out.println("Zobral si " + predmet.nazov() + ".");
    }

    private static void poloz(String kde, String id) {
        if (!INVENTAR.equals(kdeJePredmet.get(id))) {
            System.out.println("Nič také pri sebe nemáš.");
            return;
        }
        kdeJePredmet.put(id, kde);
        System.out.println("Položil si " + predmety.get(id).nazov() + ".");
    }

    private static void vypisInventar() {
        String nazvy = nazvyZobratelnychPredmetov(INVENTAR);
        if (nazvy.isEmpty()) System.out.println("Nemáš pri sebe nič.");
        else System.out.println("Máš pri sebe: " + nazvy);
    }

    private static void preskumaj(String kde, String id) {
        if (id.isEmpty()) {
            vypis(kde);
            return;
        }
        String poloha = kdeJePredmet.get(id);
        if (kde.equals(poloha) || INVENTAR.equals(poloha)) {
            System.out.println(predmety.get(id).popis());
        } else {
            System.out.println("Nič také tu nie je.");
        }
    }

    // hráč môže napísať id lokality (izba314) aj názov východu (314), vráti id lokality
    static String najdiVychod(String kde, String coNapisal) {
        for (String ciel : vychody.get(kde).keySet()) {
            if (ciel.equals(coNapisal) || lokality.get(ciel)[2].equals(coNapisal)) return ciel;
        }
        return coNapisal;
    }

    // pouzi <predmet> <ciel>, napr. pouzi kluc dvere
    private static void pouzi(String kde, String arg) {
        String[] slova = arg.split("\\s+");
        String predmet = slova[0];
        String ciel = "";
        if (slova.length > 1) ciel = slova[1];

        if (!INVENTAR.equals(kdeJePredmet.get(predmet))) {
            System.out.println("Nič také pri sebe nemáš.");
            return;
        }
        for (String[] p : pouzitia) {
            // p = POUZITIE;predmet;ciel;lokalita;efekt;odkial;kam;text
            boolean sediPredmet = p[1].equals(predmet);
            boolean sediCiel = p[2].equals(ciel);
            boolean sediLokalita = p[3].equals(kde);
            boolean cielJeTu = kde.equals(kdeJePredmet.get(ciel));
            if (sediPredmet && sediCiel && sediLokalita && cielJeTu) {
                if (p[4].equals("ODOMKNI")) {
                    vychody.get(p[5]).put(p[6], TypPrechodu.VOLNY);
                    vychody.get(p[6]).put(p[5], TypPrechodu.VOLNY);
                }
                System.out.println(p[7]);
                return;
            }
        }
        System.out.println("To nejde.");
    }

    public static void main(String[] args) {
        try {
            nacitaj("svet.txt");
        } catch (ExceptionChyba e) {
            System.out.println(e.getMessage());
            return;
        }
        String kde = START;
        System.out.println(texty.get("nazov") + "\n" + texty.get("uvod"));
        vypis(kde);
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (!kde.equals(CIEL) && sc.hasNextLine()) {
            System.out.print("> ");
            String[] c = (sc.nextLine().trim().toLowerCase() + " ").split("\\s+", 2);
            String arg = c[1].trim();
            if (c[0].equals("koniec")) break;
            else if (c[0].equals("pomoc")) System.out.println(texty.get("pomoc"));
            else if (c[0].equals("odomkni") && vychody.get(kde).containsKey(arg)) {
                vychody.get(kde).put(arg, TypPrechodu.VOLNY);
                vychody.get(arg).put(kde, TypPrechodu.VOLNY);
                System.out.println("Odomkol si.");
            } else if (c[0].equals("chod")) {
                try {
                    String ciel = najdiVychod(kde, arg);
                    TypPrechodu typ = vychody.get(kde).get(ciel);
                    if (typ == null) throw new ExceptionChyba("Tam sa odtiaľto nedostaneš.");
                    if (typ == TypPrechodu.ZAMKNUTY) throw new ExceptionChyba("Dvere sú zamknuté.");
                    if (typ == TypPrechodu.PREDMET) {
                        // napr. turniket: pustí len s kartou v inventári
                        String[] podmienka = podmienkyPrechodov.get(kde + ">" + ciel);
                        if (!INVENTAR.equals(kdeJePredmet.get(podmienka[0]))) throw new ExceptionChyba(podmienka[1]);
                        System.out.println(podmienka[2]);
                    }
                    kde = ciel;
                    if (kde.equals(CIEL)) System.out.println(texty.get("vyhra"));
                    else vypis(kde);
                } catch (ExceptionChyba e) {
                    System.out.println(e.getMessage());
                }
            } else if (c[0].equals("pouzi")) pouzi(kde, arg);
            else if (c[0].equals("hovor")) System.out.println(postavy.hovor(kde, arg));
            else if (c[0].equals("daj")) System.out.println(postavy.daj(kde, arg));
            else if (c[0].equals("vezmi")) vezmi(kde, arg);
            else if (c[0].equals("poloz")) poloz(kde, arg);
            else if (c[0].equals("inventar")) vypisInventar();
            else if (c[0].equals("preskumaj")) preskumaj(kde, arg);
            else System.out.println("Tomu nerozumiem. Napíš pomoc.");
        }
    }
}
