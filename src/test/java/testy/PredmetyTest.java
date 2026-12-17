package testy;

import org.example.Hra;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PredmetyTest {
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
        vystup.reset();
        System.setIn(new ByteArrayInputStream(prikazy.getBytes(StandardCharsets.UTF_8)));
        Hra.main(new String[0]);
        return vystup.toString(StandardCharsets.UTF_8);
    }

    // vymení energeťák za kartu u Adama
    static final String VYMENA_ZA_KARTU = "vezmi energetak\nchod kupelna\nvezmi kluc\nchod izba\npouzi kluc dvere\n"
            + "chod chodba\nchod 314\ndaj energetak adam\n";

    @org.junit.jupiter.api.Test
    void polozAVezmiKartu() {
        String text = hraj(VYMENA_ZA_KARTU + "poloz karta\nvezmi karta\nkoniec\n");
        assertTrue(text.contains("Položil si kolejní kartu."), text);
        assertTrue(text.contains("Zobral si kolejní kartu."), text);
    }

    @org.junit.jupiter.api.Test
    void inventarUkazujeNazovKarty() {
        String text = hraj(VYMENA_ZA_KARTU + "inventar\nkoniec\n");
        assertTrue(text.contains("Máš pri sebe: kľúč, kolejní karta"), text);
    }

    @org.junit.jupiter.api.Test
    void zamknuteDvereMajuTextZDat() {
        String text = hraj("chod chodba\nkoniec\n");
        assertTrue(text.contains("Dvere sú zamknuté."), text);
        assertFalse(text.contains("CHODBA"), text);
    }

    @org.junit.jupiter.api.Test
    void pomocUkazujeVezmiLenRaz() {
        String text = hraj("pomoc\nkoniec\n");
        assertEquals(1, text.split("vezmi <predmet>", -1).length - 1, text);
    }
}
