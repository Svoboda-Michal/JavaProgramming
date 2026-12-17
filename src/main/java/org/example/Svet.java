package org.example;

import org.example.postavy.Postavy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

// celý svet hry načítaný zo súboru a miesto, kde stojí hráč
public class Svet {
    private final Map<String, Lokalita> lokality = new HashMap<>();
    private final Map<String, String> texty = new HashMap<>(); // nazov, uvod, vyhra, pomoc -> text
    private final List<Pouzitie> pouzitia = new ArrayList<>();
    private final Set<String> odomknute = new HashSet<>(); // dvere, ktoré hráč odomkol, v tvare "odkial;kam"
    private final Predmety predmety = new Predmety();
    private final Postavy postavy = new Postavy(predmety.getKdeJePredmet());
    private String kde; // id lokality, kde stojí hráč

    public Svet(String subor, String start) throws ExceptionChyba {
        try (BufferedReader r = new BufferedReader(new FileReader(subor, StandardCharsets.UTF_8))) {
            String riadok;
            while ((riadok = r.readLine()) != null) {
                if (riadok.isBlank() || riadok.startsWith("#")) continue;
                nacitajRiadok(riadok.split(";"));
            }
            setKde(start);
        } catch (IOException e) {
            throw new ExceptionChyba("Súbor " + subor + " sa nepodarilo prečítať.");
        } catch (RuntimeException e) {
            throw new ExceptionChyba("Súbor " + subor + " má chybu vo formáte.");
        }
        String[] potrebneTexty = {"nazov", "uvod", "vyhra", "pomoc"};
        for (String kluc : potrebneTexty) {
            if (!texty.containsKey(kluc)) throw new ExceptionChyba("V súbore " + subor + " chýba text " + kluc + ".");
        }
    }

    private void nacitajRiadok(String[] p) {
        if (p[0].equals("LOKALITA")) {
            lokality.put(p[1], new Lokalita(p[2], p[3], p[4]));
        } else if (p[0].equals("PRECHOD")) {
            Prechod prechod = new Prechod(p[2], TypPrechodu.valueOf(p[3]));
            if (prechod.getTyp() == TypPrechodu.PREDMET) prechod.setPodmienka(p[4], p[5], p[6]);
            if (prechod.getTyp() == TypPrechodu.ZAMKNUTY) prechod.setPodmienka(p[4], p[5], "");
            lokality.get(p[1]).pridajVychod(prechod);
        } else if (p[0].equals("TEXT")) {
            texty.put(p[1], p[2]);
        } else if (p[0].equals("POUZITIE")) {
            pouzitia.add(new Pouzitie(p));
        } else if (p[0].equals("POSTAVA")) {
            postavy.pridaj(p);
        } else if (p[0].equals("PREDMET")) {
            predmety.pridaj(p);
        } else {
            throw new IllegalArgumentException();
        }
    }

    public String getKde() {
        return kde;
    }

    public void setKde(String kde) {
        if (!lokality.containsKey(kde)) throw new IllegalArgumentException();
        this.kde = kde;
    }

    public Lokalita getLokalita(String id) {
        return lokality.get(id);
    }

    public String getText(String kluc) {
        return texty.get(kluc);
    }

    public Predmety getPredmety() {
        return predmety;
    }

    public Postavy getPostavy() {
        return postavy;
    }

    public Set<String> getOdomknute() {
        return odomknute;
    }

    // hráč môže napísať id lokality (izba314) aj názov východu (314), null = tam sa ísť nedá
    public Prechod najdiVychod(String coNapisal) {
        return lokality.get(kde).getVychody().stream()
                .filter(prechod -> prechod.getKam().equals(coNapisal)
                        || lokality.get(prechod.getKam()).getNazovVychodu().equals(coNapisal))
                .findFirst()
                .orElse(null);
    }

    // null = taká kombinácia v dátach nie je
    public Pouzitie najdiPouzitie(String predmet, String ciel) {
        return pouzitia.stream()
                .filter(pouzitie -> pouzitie.sedi(predmet, ciel, kde))
                .findFirst()
                .orElse(null);
    }

    // presunie predmet, používa sa pri nahratí uloženej hry
    public void setKdeJePredmet(String id, String kam) {
        boolean znameMiesto = lokality.containsKey(kam) || kam.equals(Predmety.INVENTAR) || kam.equals("-");
        if (!predmety.existuje(id) || !znameMiesto) throw new IllegalArgumentException();
        predmety.getKdeJePredmet().put(id, kam);
    }

    // odomkne dvere oboma smermi
    public void odomkniDvere(String odkial, String kam) {
        lokality.get(odkial).getVychod(kam).setTyp(TypPrechodu.VOLNY);
        Prechod spat = lokality.get(kam).getVychod(odkial);
        if (spat != null) spat.setTyp(TypPrechodu.VOLNY);
        odomknute.add(odkial + ";" + kam);
    }
}
