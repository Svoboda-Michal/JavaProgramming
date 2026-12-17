package org.example;

import java.util.*;
import java.util.stream.Collectors;

// všetky predmety v hre a kde práve sú
public class Predmety {
    public static final String INVENTAR = "INVENTAR";

    private final Map<String, Predmet> predmety = new HashMap<>();
    private final Map<String, String> kdeJePredmet = new LinkedHashMap<>(); // id predmetu -> id lokality alebo INVENTAR

    // p = PREDMET;id;nazov;popis;lokalita;zobratelny (ANO/NIE)
    public void pridaj(String[] p) {
        if (!p[5].equals("ANO") && !p[5].equals("NIE")) throw new IllegalArgumentException();
        predmety.put(p[1], new Predmet(p[2], p[3], p[5].equals("ANO"), p[6]));
        kdeJePredmet.put(p[1], p[4]);
    }

    public Map<String, String> getKdeJePredmet() {
        return kdeJePredmet;
    }

    public boolean existuje(String id) {
        return predmety.containsKey(id);
    }

    public boolean jeTu(String kde, String id) {
        return kde.equals(kdeJePredmet.get(id));
    }

    public boolean maHrac(String id) {
        return jeTu(INVENTAR, id);
    }

    // názvy predmetov v lokalite alebo v inventári, bez objektov
    public String nazvy(String kde) {
        return kdeJePredmet.keySet().stream()
                .filter(id -> jeTu(kde, id))
                .map(id -> predmety.get(id))
                .filter(predmet -> predmet.isZobratelny())
                .map(predmet -> predmet.getNazov())
                .collect(Collectors.joining(", "));
    }

    public String vezmi(String kde, String id) {
        if (!jeTu(kde, id)) return "Nič také tu nie je.";
        Predmet predmet = predmety.get(id);
        if (!predmet.isZobratelny()) return "To si nezoberieš.";
        kdeJePredmet.put(id, INVENTAR);
        return "Zobral si " + predmet.getNazov4() + ".";
    }

    public String poloz(String kde, String id) {
        if (!maHrac(id)) return "Nič také pri sebe nemáš.";
        kdeJePredmet.put(id, kde);
        return "Položil si " + predmety.get(id).getNazov4() + ".";
    }

    public String inventar() {
        String nazvy = nazvy(INVENTAR);
        if (nazvy.isEmpty()) return "Nemáš pri sebe nič.";
        return "Máš pri sebe: " + nazvy;
    }

    public String preskumaj(String kde, String id) {
        if (!jeTu(kde, id) && !maHrac(id)) return "Nič také tu nie je.";
        return predmety.get(id).getPopis();
    }
}
