package testy;

import org.example.Hra;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HraTest {
    InputStream povodnyVstup;
    PrintStream povodnyVystup;
    ByteArrayOutputStream vystup;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        povodnyVstup = System.in;
        povodnyVystup = System.out;
        vystup = new ByteArrayOutputStream();
        System.setOut(new PrintStream(vystup, true, StandardCharsets.UTF_8));
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        System.setIn(povodnyVstup);
        System.setOut(povodnyVystup);
    }

    // spustí hru so zadanými príkazmi a vráti všetko, čo hra vypísala
    String hraj(String prikazy) {
        System.setIn(new ByteArrayInputStream(prikazy.getBytes(StandardCharsets.UTF_8)));
        Hra.main(new String[0]);
        return vystup.toString(StandardCharsets.UTF_8);
    }

    @org.junit.jupiter.api.Test
    void vyhra() {
        String text = hraj("odomkni chodba\nchod chodba\nchod vratnica\nodomkni von\nchod von\n");
        assertTrue(text.contains("VÝHRA!"), "Hra sa nedala vyhrať. Výstup hry:\n" + text);
    }

    @org.junit.jupiter.api.Test
    void zamknuteDvere() {
        String text = hraj("chod chodba\nkoniec\n");
        assertTrue(text.contains("Dvere sú zamknuté."), "Chýba hláška o zamknutých dverách. Výstup hry:\n" + text);
        assertFalse(text.contains("CHODBA"), "Hráč prešiel zamknutými dverami. Výstup hry:\n" + text);
    }

    @org.junit.jupiter.api.Test
    void nedostupneMiesto() {
        String text = hraj("chod von\nkoniec\n");
        assertTrue(text.contains("Tam sa odtiaľto nedostaneš."), "Hráč sa dostal na miesto bez prechodu. Výstup hry:\n" + text);
    }

    @org.junit.jupiter.api.Test
    void hovorSVratnickou() {
        String text = hraj("odomkni chodba\nchod chodba\nchod vratnica\nhovor vratnicka\nkoniec\n");
        assertTrue(text.contains("Bez kolejní karty ťa von nepustím."), text);
    }

    @org.junit.jupiter.api.Test
    void adamNieJeVIzbe() {
        String text = hraj("hovor adam\nkoniec\n");
        assertTrue(text.contains("Nikto taký tu nie je."), text);
    }

    @org.junit.jupiter.api.Test
    void hovorBezMena() {
        String text = hraj("hovor\nkoniec\n");
        assertTrue(text.contains("S kým mám hovoriť?"), text);
    }
}
