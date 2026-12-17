package testy;

import org.example.postavy.Postavy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy třídy Postavy.
 */
public class PostavyTest {

    private static final String ADAM = "POSTAVA;adam;Adam;314;energetak;karta;Adam si zobral energeťák. Dostal si kolejní kartu.;VYMENA;Kartu mám, ale bez energeťáku nevstanem. Prines mi ho.;Vďaka, veľa šťastia na skúške!";
    private static final String VRATNICKA = "POSTAVA;vratnicka;vrátnička;vratnica;-;-;-;karta;Bez kolejní karty ťa von nepustím.;Tak šup, nech to stihneš.";

    private static final String ADAM_PRED = "Adam: „Kartu mám, ale bez energeťáku nevstanem. Prines mi ho.“";
    private static final String ADAM_PO = "Adam: „Vďaka, veľa šťastia na skúške!“";
    private static final String VRATNICKA_PRED = "vrátnička: „Bez kolejní karty ťa von nepustím.“";
    private static final String VRATNICKA_PO = "vrátnička: „Tak šup, nech to stihneš.“";
    private static final String VYMENA = "Adam si zobral energeťák. Dostal si kolejní kartu.";

    private Map<String, String> kdeJePredmet;
    private Postavy postavy;

    @BeforeEach
    public void setUp() {
        kdeJePredmet = new HashMap<>();
        kdeJePredmet.put("energetak", "izba");
        kdeJePredmet.put("kluc", "kupelna");
        kdeJePredmet.put("karta", "-");
        postavy = new Postavy(kdeJePredmet);
        postavy.pridaj(ADAM.split(";"));
        postavy.pridaj(VRATNICKA.split(";"));
    }

    // mena

    @Test
    public void testMenaAdam() {
        assertEquals("Adam", postavy.mena("314"));
    }

    @Test
    public void testMenaVratnicka() {
        assertEquals("vrátnička", postavy.mena("vratnica"));
    }

    @Test
    public void testMenaPrazdnaLokalita() {
        assertEquals("", postavy.mena("izba"));
    }

    @Test
    public void testMenaDvePostavy() {
        postavy.pridaj("POSTAVA;eva;Eva;314;-;-;-;VYMENA;Ahoj.;Čau.".split(";"));
        String mena = postavy.mena("314");
        // pořadí není dané
        assertTrue(mena.equals("Adam, Eva") || mena.equals("Eva, Adam"), mena);
    }

    // vymaz

    @Test
    public void testVymazOdstraniPostavy() {
        postavy.vymaz();
        assertEquals("", postavy.mena("314"));
        assertEquals("Nikto taký tu nie je.", postavy.hovor("314", "adam"));
    }

    @Test
    public void testVymazZabudneVymenu() {
        kdeJePredmet.put("energetak", "INVENTAR");
        postavy.daj("314", "energetak adam");
        postavy.vymaz();
        postavy.pridaj(ADAM.split(";"));
        assertEquals(ADAM_PRED, postavy.hovor("314", "adam"));
    }

    // hovor

    @Test
    public void testHovorBezMena() {
        assertEquals("S kým mám hovoriť?", postavy.hovor("314", ""));
    }

    @Test
    public void testHovorNeznamaPostava() {
        assertEquals("Nikto taký tu nie je.", postavy.hovor("314", "fero"));
    }

    @Test
    public void testHovorPostavaJeInde() {
        assertEquals("Nikto taký tu nie je.", postavy.hovor("izba", "adam"));
        assertEquals("Nikto taký tu nie je.", postavy.hovor("314", "vratnicka"));
    }

    @Test
    public void testHovorMenoSDiakritikouNieJeId() {
        assertEquals("Nikto taký tu nie je.", postavy.hovor("vratnica", "vrátnička"));
    }

    @Test
    public void testHovorAdamPredVymenou() {
        assertEquals(ADAM_PRED, postavy.hovor("314", "adam"));
    }

    @Test
    public void testHovorAdamKedHracLenMaEnergetak() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals(ADAM_PRED, postavy.hovor("314", "adam"));
    }

    @Test
    public void testHovorAdamKartaBezVymeny() {
        kdeJePredmet.put("karta", "INVENTAR");
        assertEquals(ADAM_PRED, postavy.hovor("314", "adam"));
    }

    @Test
    public void testHovorAdamPoVymene() {
        kdeJePredmet.put("energetak", "INVENTAR");
        postavy.daj("314", "energetak adam");
        assertEquals(ADAM_PO, postavy.hovor("314", "adam"));
    }

    @Test
    public void testHovorVratnickaBezKarty() {
        assertEquals(VRATNICKA_PRED, postavy.hovor("vratnica", "vratnicka"));
    }

    @Test
    public void testHovorVratnickaSKartou() {
        kdeJePredmet.put("karta", "INVENTAR");
        assertEquals(VRATNICKA_PO, postavy.hovor("vratnica", "vratnicka"));
    }

    @Test
    public void testHovorVratnickaKedKartaLeziNaVratnici() {
        kdeJePredmet.put("karta", "vratnica");
        assertEquals(VRATNICKA_PRED, postavy.hovor("vratnica", "vratnicka"));
    }

    // daj

    @Test
    public void testDajBezSlov() {
        assertEquals("Čo a komu mám dať?", postavy.daj("314", ""));
    }

    @Test
    public void testDajBezPostavy() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals("Čo a komu mám dať?", postavy.daj("314", "energetak"));
        assertEquals("INVENTAR", kdeJePredmet.get("energetak"));
    }

    @Test
    public void testDajPredmetNemam() {
        assertEquals("Nič také pri sebe nemáš.", postavy.daj("314", "energetak adam"));
        assertEquals("izba", kdeJePredmet.get("energetak"));
        assertEquals("-", kdeJePredmet.get("karta"));
    }

    @Test
    public void testDajNeznamyPredmet() {
        assertEquals("Nič také pri sebe nemáš.", postavy.daj("314", "pizza adam"));
    }

    @Test
    public void testDajNemamPredmetAniPostavu() {
        assertEquals("Nič také pri sebe nemáš.", postavy.daj("izba", "energetak adam"));
    }

    @Test
    public void testDajPostavaJeInde() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals("Nikto taký tu nie je.", postavy.daj("chodba", "energetak adam"));
        assertEquals("INVENTAR", kdeJePredmet.get("energetak"));
    }

    @Test
    public void testDajNeznamaPostava() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals("Nikto taký tu nie je.", postavy.daj("314", "energetak fero"));
        assertEquals("INVENTAR", kdeJePredmet.get("energetak"));
    }

    @Test
    public void testDajAdamNechceKluc() {
        kdeJePredmet.put("kluc", "INVENTAR");
        assertEquals("Toto nechcem.", postavy.daj("314", "kluc adam"));
        assertEquals("INVENTAR", kdeJePredmet.get("kluc"));
        assertEquals("-", kdeJePredmet.get("karta"));
        assertEquals(ADAM_PRED, postavy.hovor("314", "adam"));
    }

    @Test
    public void testDajVratnickaNicNechce() {
        kdeJePredmet.put("energetak", "INVENTAR");
        kdeJePredmet.put("karta", "INVENTAR");
        assertEquals("Toto nechcem.", postavy.daj("vratnica", "energetak vratnicka"));
        assertEquals("Toto nechcem.", postavy.daj("vratnica", "karta vratnicka"));
        assertEquals("INVENTAR", kdeJePredmet.get("karta"));
    }

    @Test
    public void testDajVymena() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals(VYMENA, postavy.daj("314", "energetak adam"));
        assertEquals("-", kdeJePredmet.get("energetak"));
        assertEquals("INVENTAR", kdeJePredmet.get("karta"));
    }

    @Test
    public void testDajDvakrat() {
        kdeJePredmet.put("energetak", "INVENTAR");
        postavy.daj("314", "energetak adam");
        assertEquals("Nič také pri sebe nemáš.", postavy.daj("314", "energetak adam"));
    }

    @Test
    public void testVratnickaPoVymene() {
        kdeJePredmet.put("energetak", "INVENTAR");
        postavy.daj("314", "energetak adam");
        assertEquals(VRATNICKA_PO, postavy.hovor("vratnica", "vratnicka"));
    }

    @Test
    public void testDajViacMedzier() {
        kdeJePredmet.put("energetak", "INVENTAR");
        assertEquals(VYMENA, postavy.daj("314", "energetak   adam"));
    }
}
