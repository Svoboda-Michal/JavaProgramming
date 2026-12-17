package org.example;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

// hlavná slučka hry a príkazy hráča
public class Hra {
    private static final String SUBOR = "svet.txt";
    private static final String START = "izba";
    private static final String CIEL = "von";

    private Svet svet;
    private final Map<String, Prikaz> prikazy = new HashMap<>(); // názov príkazu -> čo sa má vykonať

    private Hra() throws ExceptionChyba {
        svet = new Svet(SUBOR, START);

        prikazy.put("chod", arg -> chod(arg));
        prikazy.put("preskumaj", arg -> preskumaj(arg));
        prikazy.put("vezmi", arg -> System.out.println(svet.getPredmety().vezmi(svet.getKde(), arg)));
        prikazy.put("poloz", arg -> System.out.println(svet.getPredmety().poloz(svet.getKde(), arg)));
        prikazy.put("inventar", arg -> System.out.println(svet.getPredmety().inventar()));
        prikazy.put("pouzi", arg -> pouzi(arg));
        prikazy.put("hovor", arg -> System.out.println(svet.getPostavy().hovor(svet.getKde(), arg)));
        prikazy.put("daj", arg -> System.out.println(svet.getPostavy().daj(svet.getKde(), arg)));
        prikazy.put("uloz", arg -> uloz(arg));
        prikazy.put("nahraj", arg -> nahraj(arg));
        prikazy.put("pomoc", arg -> System.out.println(svet.getText("pomoc")));
    }

    public static void main(String[] args) {
        try {
            new Hra().hraj();
        } catch (ExceptionChyba e) {
            System.out.println(e.getMessage());
        }
    }

    private void hraj() {
        System.out.println(svet.getText("nazov") + "\n" + svet.getText("uvod"));
        System.out.println();
        vypis();
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (!svet.getKde().equals(CIEL)) {
            System.out.println();
            System.out.print("> ");
            System.out.flush();
            if (!sc.hasNextLine()) break;
            String[] c = (sc.nextLine().trim().toLowerCase() + " ").split("\\s+", 2);
            if (c[0].equals("koniec")) break;
            try {
                if (!prikazy.containsKey(c[0])) throw new ExceptionChyba("Tomu nerozumiem. Napíš pomoc.");
                prikazy.get(c[0]).vykonaj(c[1].trim());
            } catch (ExceptionChyba e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // popis lokality, kde stojí hráč
    private void vypis() {
        Lokalita lokalita = svet.getLokalita(svet.getKde());
        System.out.println(lokalita.getNazov().toUpperCase() + "\n" + lokalita.getPopis());
        String nazvy = svet.getPredmety().nazvy(svet.getKde());
        if (!nazvy.isEmpty()) System.out.println("Predmety: " + nazvy);
        String mena = svet.getPostavy().mena(svet.getKde());
        if (!mena.isEmpty()) System.out.println("Postavy: " + mena);
        // vypisujú sa všetky východy, aj zamknuté (podľa zadania)
        String vychody = lokalita.getVychody().stream()
                .map(prechod -> svet.getLokalita(prechod.getKam()).getNazovVychodu())
                .collect(Collectors.joining(", "));
        System.out.println("Východy: " + vychody);
    }

    private void chod(String arg) throws ExceptionChyba {
        Prechod prechod = svet.najdiVychod(arg);
        if (prechod == null) throw new ExceptionChyba("Tam sa odtiaľto nedostaneš.");
        if (prechod.getTyp() == TypPrechodu.ZAMKNUTY) throw new ExceptionChyba(prechod.getTextKedHoNemas());
        if (prechod.getTyp() == TypPrechodu.PREDMET) {
            // napr. turniket: pustí len s kartou v inventári
            if (!svet.getPredmety().maHrac(prechod.getPotrebnyPredmet())) {
                throw new ExceptionChyba(prechod.getTextKedHoNemas());
            }
            System.out.println(prechod.getTextKedHoMas());
        }
        svet.setKde(prechod.getKam());
        if (svet.getKde().equals(CIEL)) System.out.println(svet.getText("vyhra"));
        else vypis();
    }

    private void preskumaj(String arg) {
        if (arg.isEmpty()) vypis();
        else System.out.println(svet.getPredmety().preskumaj(svet.getKde(), arg));
    }

    // pouzi <predmet> <ciel>, napr. pouzi kluc dvere
    private void pouzi(String arg) throws ExceptionChyba {
        String[] slova = arg.split("\\s+");
        String predmet = slova[0];
        String ciel = "";
        if (slova.length > 1) ciel = slova[1];

        if (!svet.getPredmety().maHrac(predmet)) throw new ExceptionChyba("Nič také pri sebe nemáš.");
        Pouzitie pouzitie = svet.najdiPouzitie(predmet, ciel);
        if (pouzitie == null || !svet.getPredmety().jeTu(svet.getKde(), ciel)) throw new ExceptionChyba("To nejde.");
        if (pouzitie.getEfekt().equals("ODOMKNI")) svet.odomkniDvere(pouzitie.getOdkial(), pouzitie.getKam());
        System.out.println(pouzitie.getText());
    }

    private void uloz(String arg) throws ExceptionChyba {
        Ukladanie.uloz(svet, arg);
        System.out.println("Hra je uložená.");
    }

    private void nahraj(String arg) throws ExceptionChyba {
        Svet novy = new Svet(SUBOR, START);
        Ukladanie.nahraj(novy, arg);
        svet = novy; // až keď sa všetko podarilo, inak zostane pôvodná hra
        vypis();
    }
}
