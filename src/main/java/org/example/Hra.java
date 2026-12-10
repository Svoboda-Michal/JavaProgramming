package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Hra {
    //ARTEM
    enum TypPrechodu { VOLNY, ZAMKNUTY }

    static final String START = "izba";

    static class ExceptionChyba extends Exception {
        ExceptionChyba(String sprava) { super(sprava); }
    }

    static Map<String, String[]> lokality = new HashMap<>();
    static Map<String, Map<String, TypPrechodu>> vychody = new HashMap<>();
    static final Map<String, String[]> postavy = new HashMap<>(); // id -> celý řádek
    static final Set<String> postavyPoVymene = new HashSet<>(); // už dostaly, co chtěly

    static void nacitaj(String subor) throws ExceptionChyba {
        postavy.clear();
        postavyPoVymene.clear();
        try (BufferedReader r = new BufferedReader(new FileReader(subor, StandardCharsets.UTF_8))) {
            String riadok;
            while ((riadok = r.readLine()) != null) {
                if (riadok.isBlank() || riadok.startsWith("#")) continue;
                String[] p = riadok.split(";");
                if (p[0].equals("LOKALITA")) {
                    lokality.put(p[1], new String[]{p[2], p[3]});
                    vychody.put(p[1], new LinkedHashMap<>());
                } else if (p[0].equals("PRECHOD")) {
                    vychody.get(p[1]).put(p[2], TypPrechodu.valueOf(p[3]));
                } else if (p[0].equals("POSTAVA")) {
                    postavy.put(p[1], p); // [1] id
                }
            }
        } catch (IOException e) {
            throw new ExceptionChyba("Súbor " + subor + " sa nepodarilo prečítať.");
        } catch (RuntimeException e) {
            throw new ExceptionChyba("Súbor " + subor + " má chybu vo formáte.");
        }
    }

    static List<String> otvorene(String kde) {
        List<String> ciele = new ArrayList<>(vychody.get(kde).keySet());
        Iterator<String> it = ciele.iterator();
        while (it.hasNext()) {
            if (vychody.get(kde).get(it.next()) == TypPrechodu.ZAMKNUTY) it.remove();
        }
        return ciele;
    }

    static void vypis(String kde) {
        System.out.println("\n" + lokality.get(kde)[0].toUpperCase() + "\n" + lokality.get(kde)[1]);
        System.out.println("Východy: " + String.join(", ", otvorene(kde)));
    }

    /**
     * Rozhovor s postavou.
     *
     * @param kde aktuální lokace
     * @param arg id postavy
     * @return odpověď hry
     */
    static String hovor(String kde, String arg) {
        if (arg.isEmpty()) return "S kým mám hovoriť?";
        String[] postava = postavy.get(arg);
        // [2] jméno, [3] lokace, [7] kdy věta po, [8] věta před, [9] věta po
        if (postava == null || !postava[3].equals(kde)) return "Nikto taký tu nie je.";
        if (postava[7].equals("VYMENA") && postavyPoVymene.contains(arg)) {
            return postava[2] + ": " + postava[9];
        }
        return postava[2] + ": " + postava[8];
    }

    public static void main(String[] args) {
        try {
            nacitaj("svet.txt");
        } catch (ExceptionChyba e) {
            System.out.println(e.getMessage());
            return;
        }
        String kde = START;
        System.out.println("ÚTEK Z KOLEJE\nDostaň sa von! (príkazy: chod, odomkni, pomoc, koniec)");
        vypis(kde);
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (!kde.equals("von") && sc.hasNextLine()) {
            System.out.print("> ");
            String[] c = (sc.nextLine().trim().toLowerCase() + " ").split("\\s+", 2);
            String arg = c[1].trim();
            if (c[0].equals("koniec")) break;
            else if (c[0].equals("pomoc")) System.out.println("Príkazy: chod <miesto>, odomkni <miesto>, hovor <postava>, pomoc, koniec");
            else if (c[0].equals("odomkni") && vychody.get(kde).containsKey(arg)) {
                vychody.get(kde).put(arg, TypPrechodu.VOLNY);
                vychody.get(arg).put(kde, TypPrechodu.VOLNY);
                System.out.println("Odomkol si.");
            } else if (c[0].equals("chod")) {
                try {
                    if (!vychody.get(kde).containsKey(arg)) throw new ExceptionChyba("Tam sa odtiaľto nedostaneš.");
                    if (!otvorene(kde).contains(arg)) throw new ExceptionChyba("Dvere sú zamknuté.");
                    kde = arg;
                    vypis(kde);
                } catch (ExceptionChyba e) {
                    System.out.println(e.getMessage());
                }
            } else if (c[0].equals("hovor")) System.out.println(hovor(kde, arg));
            else System.out.println("Tomu nerozumiem. Napíš pomoc.");
        }
    }
}