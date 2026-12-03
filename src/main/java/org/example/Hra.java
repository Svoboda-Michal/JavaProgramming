package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Hra {
    //ARTEM
    enum TypPrechodu { VOLNY, ZAMKNUTY }

    static class ExceptionChyba extends Exception {
        ExceptionChyba(String sprava) { super(sprava); }
    }

    static Map<String, String[]> lokality = new HashMap<>();
    static Map<String, Map<String, TypPrechodu>> vychody = new HashMap<>();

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

    public static void main(String[] args) {
        try {
            nacitaj("svet.txt");
        } catch (ExceptionChyba e) {
            System.out.println(e.getMessage());
            return;
        }
        String kde = "izba";
        System.out.println("ÚTEK Z KOLEJE\nDostaň sa von! (príkazy: chod, odomkni, pomoc, koniec)");
        vypis(kde);
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (!kde.equals("von") && sc.hasNextLine()) {
            System.out.print("> ");
            String[] c = (sc.nextLine().trim().toLowerCase() + " ").split("\\s+", 2);
            String arg = c[1].trim();
            if (c[0].equals("koniec")) break;
            else if (c[0].equals("pomoc")) System.out.println("Príkazy: chod <miesto>, odomkni <miesto>, pomoc, koniec");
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
            } else System.out.println("Tomu nerozumiem. Napíš pomoc.");
        }
    }
}