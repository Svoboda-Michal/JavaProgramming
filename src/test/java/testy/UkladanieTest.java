package testy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UkladanieTest {
    // zoberie kľúč a odomkne dvere, hráč stojí na chodbe
    static final String NA_CHODBU = "chod kupelna\nvezmi kluc\nchod izba\npouzi kluc dvere\nchod chodba\n";

    HraTest hra = new HraTest();

    @BeforeEach
    void setUp() {
        hra.setUp();
    }

    @AfterEach
    void tearDown() {
        hra.tearDown();
        new File("ulozene/junittest.txt").delete();
    }

    // príklad z GDD: kľúč, odomknuté dvere a uloženie na chodbe
    @Test
    void ulozenieNaChodbe() {
        String ulozenie = hra.hraj(NA_CHODBU + "uloz junittest\nkoniec\n");
        assertTrue(ulozenie.contains("Hra je uložená."), ulozenie);

        String text = hra.hraj("nahraj junittest\ninventar\nchod izba\nchod kupelna\nkoniec\n");
        assertTrue(text.contains("CHODBA"), text);
        assertTrue(text.contains("Máš pri sebe: kľúč"), text);
        assertFalse(text.contains("Dvere sú zamknuté."), text);
        assertTrue(text.contains("KÚPEĽŇA"), text);
        assertFalse(text.contains("Predmety: kľúč"), text);
    }

    @Test
    void polozenyPredmetZostaneNaMieste() {
        hra.hraj(NA_CHODBU + "poloz kluc\nuloz junittest\nkoniec\n");
        String text = hra.hraj("nahraj junittest\ninventar\nkoniec\n");
        assertTrue(text.contains("Predmety: kľúč"), text);
        assertTrue(text.contains("Nemáš pri sebe nič."), text);
    }

    @Test
    void adamSiPamataVymenu() {
        hra.hraj("vezmi energetak\n" + NA_CHODBU + "chod 314\ndaj energetak adam\nuloz junittest\nkoniec\n");
        String text = hra.hraj("nahraj junittest\nhovor adam\ninventar\nchod chodba\nchod vratnica\nchod von\n");
        assertTrue(text.contains("Vďaka, veľa šťastia na skúške!"), text);
        assertTrue(text.contains("kolejní karta"), text);
        assertTrue(text.contains("VÝHRA!"), text);
    }

    @Test
    void nahratieVratiStarsiStav() {
        String text = hra.hraj("uloz junittest\nvezmi energetak\n" + NA_CHODBU + "nahraj junittest\ninventar\nchod chodba\nkoniec\n");
        assertTrue(text.contains("Nemáš pri sebe nič."), text);
        assertTrue(text.contains("Dvere sú zamknuté."), text);
    }

    @Test
    void neexistujucaHraNicNezmeni() {
        String text = hra.hraj("vezmi energetak\nnahraj neexistuje\ninventar\nkoniec\n");
        assertTrue(text.contains("Uložená hra neexistuje."), text);
        assertTrue(text.contains("Máš pri sebe: energeťák"), text);
    }

    @Test
    void zlyNazov() {
        String text = hra.hraj("uloz\nuloz ../junittest\nnahraj\nnahraj ../svet\nkoniec\n");
        assertEquals(2, text.split("Zadaj názov hry", -1).length - 1, text);
        assertEquals(2, text.split("Uložená hra neexistuje.", -1).length - 1, text);
    }

    // poškodený súbor nesmie hru zhodiť ani zmeniť
    @Test
    void poskodenaHraNicNezmeni() throws IOException {
        String[] poskodene = {
                "",
                "KDE",
                "KDE;blbost",
                "KDE;izba\nPREDMET;kluc",
                "KDE;izba\nPREDMET;mec;INVENTAR",
                "KDE;izba\nPREDMET;kluc;blbost",
                "KDE;izba\nODOMKNUTE;a;b",
                "KDE;izba\nVYMENA;fero"
        };
        new File("ulozene").mkdir();
        for (String obsah : poskodene) {
            Files.writeString(Path.of("ulozene/junittest.txt"), obsah);
            String text = hra.hraj("vezmi energetak\nchod kupelna\nnahraj junittest\ninventar\npreskumaj\nkoniec\n");
            assertTrue(text.contains("Uložená hra je poškodená."), obsah + "\n" + text);
            assertTrue(text.contains("Máš pri sebe: energeťák"), obsah + "\n" + text);
            assertEquals(2, text.split("KÚPEĽŇA", -1).length - 1, obsah + "\n" + text);
        }
    }
}
