package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Hra {
    //ARTEM
    enum TypPrechodu { VOLNY, ZAMKNUTY }

    static final String START = "izba";
    static final String CIEL = "von";

    static class ExceptionChyba extends Exception {
        ExceptionChyba(String sprava) { super(sprava); }
    }

    // id lokality -> {nazov, popis, nazovVychodu}
    static Map<String, String[]> lokality = new HashMap<>();
    static Map<String, Map<String, TypPrechodu>> vychody = new HashMap<>();
    // kluc textu (nazov, uvod, vyhra, pomoc) -> text
    static Map<String, String> texty = new HashMap<>();

    static void nacitaj(String subor) throws ExceptionChyba {
        lokality.clear();
        vychody.clear();
        texty.clear();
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
                } else if (p[0].equals("TEXT")) {
                    texty.put(p[1], p[2]);
                }
            }
            for (String kluc : new String[]{"nazov", "uvod", "vyhra", "pomoc"}) {
                if (!texty.containsKey(kluc)) throw new ExceptionChyba("V súbore " + subor + " chýba text " + kluc + ".");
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
        // vypisujú sa všetky východy, aj zamknuté (podľa zadania)
        List<String> nazvy = new ArrayList<>();
        for (String ciel : vychody.get(kde).keySet()) nazvy.add(lokality.get(ciel)[2]);
        System.out.println("Východy: " + String.join(", ", nazvy));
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
                    if (!vychody.get(kde).containsKey(arg)) throw new ExceptionChyba("Tam sa odtiaľto nedostaneš.");
                    if (!otvorene(kde).contains(arg)) throw new ExceptionChyba("Dvere sú zamknuté.");
                    kde = arg;
                    if (kde.equals(CIEL)) System.out.println(texty.get("vyhra"));
                    else vypis(kde);
                } catch (ExceptionChyba e) {
                    System.out.println(e.getMessage());
                }
            } else System.out.println("Tomu nerozumiem. Napíš pomoc.");
        }
    }
}