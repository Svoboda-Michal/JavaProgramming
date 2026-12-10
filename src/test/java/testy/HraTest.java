package testy;

import org.example.Hra;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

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
        vystup.reset();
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

    @org.junit.jupiter.api.Test
    void vezmeEnergetakDoInventara() {
        String text = hraj("vezmi energetak\ninventar\npreskumaj\nkoniec\n");
        assertTrue(text.contains("Zobral si energeťák."), text);
        assertTrue(text.contains("Máš pri sebe: energeťák"), text);
        assertEquals(1, text.lines().filter(line -> line.startsWith("Predmety:")).count(), text);
    }

    @org.junit.jupiter.api.Test
    void inventarJeNaZaciatkuPrazdny() {
        String text = hraj("inventar\nkoniec\n");
        assertTrue(text.contains("Nemáš pri sebe nič."), text);
    }

    @org.junit.jupiter.api.Test
    void klucSaNedaZobratZIzby() {
        String text = hraj("vezmi kluc\nkoniec\n");
        assertTrue(text.contains("Nič také tu nie je."), text);
    }

    @org.junit.jupiter.api.Test
    void dvereSaNedajuZobrat() {
        String text = hraj("vezmi dvere\nkoniec\n");
        assertTrue(text.contains("To si nezoberieš."), text);
    }

    @org.junit.jupiter.api.Test
    void klucSaNedaPolozitBezKluca() {
        String text = hraj("poloz kluc\nkoniec\n");
        assertTrue(text.contains("Nič také pri sebe nemáš."), text);
    }

    @org.junit.jupiter.api.Test
    void polozenyEnergetakSaZobraziVKupelni() {
        String text = hraj("vezmi energetak\nchod kupelna\npoloz energetak\npreskumaj\ninventar\nkoniec\n");
        assertTrue(text.contains("Položil si energeťák."), text);
        assertEquals(2, text.lines().filter("KÚPEĽŇA"::equals).count(), text);
        assertTrue(text.contains("Predmety: energeťák, kľúč"), text);
        assertTrue(text.contains("Nemáš pri sebe nič."), text);
    }

    @org.junit.jupiter.api.Test
    void preskumaDvere() {
        String text = hraj("preskumaj dvere\nkoniec\n");
        assertTrue(text.contains("Dvere na chodbu."), text);
    }

    @org.junit.jupiter.api.Test
    void vypisIzbyObsahujeZobratelnePredmety() {
        String text = hraj("koniec\n");
        assertEquals(List.of("Predmety: energeťák"), text.lines().filter(line -> line.startsWith("Predmety:")).toList(), text);
    }

    @org.junit.jupiter.api.Test
    void preskumaPredmetVInventari() {
        String text = hraj("vezmi energetak\nchod kupelna\npreskumaj energetak\nkoniec\n");
        assertTrue(text.contains("Plechovka energeťáku, ešte studená."), text);
    }

    @org.junit.jupiter.api.Test
    void nepreskumaPredmetVInomMieste() {
        String text = hraj("preskumaj kluc\nkoniec\n");
        assertTrue(text.contains("Nič také tu nie je."), text);
    }

    @org.junit.jupiter.api.Test
    void novaHraObnoviPolohuPredmetov() {
        hraj("vezmi energetak\nkoniec\n");
        String text = hraj("inventar\nkoniec\n");
        assertTrue(text.contains("Predmety: energeťák"), text);
        assertTrue(text.contains("Nemáš pri sebe nič."), text);
    }

    @org.junit.jupiter.api.Test
    void hovorSAdamom() {
        String text = hraj("odomkni chodba\nchod chodba\nchod izba314\nhovor adam\nkoniec\n");
        assertTrue(text.contains("Kartu mám, ale bez energeťáku nevstanem. Prines mi ho."), text);
    }

    @org.junit.jupiter.api.Test
    void vypisUkazujePostavy() {
        String text = hraj("odomkni chodba\nchod chodba\nchod izba314\nchod chodba\nchod vratnica\nkoniec\n");
        assertTrue(text.contains("Postavy: Adam"), text);
        assertTrue(text.contains("Postavy: vrátnička"), text);
    }

    // vezme energeťák a dojde k Adamovi
    String kAdamovi = "vezmi energetak\nodomkni chodba\nchod chodba\nchod izba314\n";

    @org.junit.jupiter.api.Test
    void vymenaSAdamom() {
        String text = hraj(kAdamovi + "daj energetak adam\ninventar\nhovor adam\nkoniec\n");
        assertTrue(text.contains("Adam si zobral energeťák. Dostal si kolejní kartu."), text);
        assertTrue(text.contains("Máš pri sebe: kolejní karta"), text);
        assertFalse(text.contains("Máš pri sebe: energeťák"), text);
        assertTrue(text.contains("Vďaka, veľa šťastia na skúške!"), text);
    }

    @org.junit.jupiter.api.Test
    void vratnickaPoVymene() {
        String text = hraj(kAdamovi + "daj energetak adam\nchod chodba\nchod vratnica\nhovor vratnicka\nkoniec\n");
        assertTrue(text.contains("Tak šup, nech to stihneš."), text);
    }

    @org.junit.jupiter.api.Test
    void adamNechceKluc() {
        String text = hraj("chod kupelna\nvezmi kluc\nchod izba\n" + kAdamovi + "daj kluc adam\nkoniec\n");
        assertTrue(text.contains("Toto nechcem."), text);
    }

    @org.junit.jupiter.api.Test
    void vratnickaNicNechce() {
        String text = hraj("vezmi energetak\nodomkni chodba\nchod chodba\nchod vratnica\ndaj energetak vratnicka\nkoniec\n");
        assertTrue(text.contains("Toto nechcem."), text);
    }

    @org.junit.jupiter.api.Test
    void dajBezPredmetuAleboPostavy() {
        String text = hraj("daj\ndaj kluc adam\nvezmi energetak\ndaj energetak adam\nkoniec\n");
        assertTrue(text.contains("Čo a komu mám dať?"), text);
        assertTrue(text.contains("Nič také pri sebe nemáš."), text);
        assertTrue(text.contains("Nikto taký tu nie je."), text);
    }

    @org.junit.jupiter.api.Test
    void poradieVoVypiseLokality() {
        String text = hraj(kAdamovi + "poloz energetak\npreskumaj\nkoniec\n").replace("\r", "");
        assertTrue(text.contains("Predmety: energeťák\nPostavy: Adam\nVýchody: chodba"), text);
    }

    @org.junit.jupiter.api.Test
    void lokalitaBezPostavNemaRiadokPostavy() {
        String text = hraj("koniec\n");
        assertFalse(text.contains("Postavy:"), text);
    }

    @org.junit.jupiter.api.Test
    void polozenyEnergetakSaNedaDat() {
        String text = hraj(kAdamovi + "poloz energetak\ndaj energetak adam\nkoniec\n");
        assertTrue(text.contains("Nič také pri sebe nemáš."), text);
    }

    @org.junit.jupiter.api.Test
    void vratnickaKedHracPoloziKartu() {
        String text = hraj(kAdamovi + "daj energetak adam\nchod chodba\nchod vratnica\npoloz karta\nhovor vratnicka\nkoniec\n");
        assertTrue(text.contains("Bez kolejní karty ťa von nepustím."), text);
        assertFalse(text.contains("Tak šup, nech to stihneš."), text);
    }

    @org.junit.jupiter.api.Test
    void prikazyVelkymiPismenami() {
        String text = hraj(kAdamovi + "HOVOR ADAM\nkoniec\n");
        assertTrue(text.contains("Kartu mám, ale bez energeťáku nevstanem."), text);
    }

    @org.junit.jupiter.api.Test
    void novaHraZabudneVymenu() {
        hraj(kAdamovi + "daj energetak adam\nkoniec\n");
        String text = hraj(kAdamovi + "hovor adam\nkoniec\n");
        assertTrue(text.contains("Kartu mám, ale bez energeťáku nevstanem."), text);
        assertFalse(text.contains("Vďaka, veľa šťastia na skúške!"), text);
    }

    @org.junit.jupiter.api.Test
    void pomocUkazujeHovorADaj() {
        String text = hraj("pomoc\nkoniec\n");
        assertTrue(text.contains("hovor <postava>, daj <predmet> <postava>"), text);
    }
}
