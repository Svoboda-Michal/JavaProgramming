# Útek z koleje

Textová hra v Jave. Zobudil si sa zamknutý v izbe a o hodinu máš skúšku. Dostaň sa z koleje von!

## Spustenie

Treba JDK 25.

**V IntelliJ IDEA:** otvor priečinok projektu a spusti `Hra` (`src/main/java/org/example/Hra.java`).

**V termináli**, z hlavného priečinka projektu:

```bash
java src/main/java/org/example/Hra.java
```

Hra číta súbor `svet.txt` z priečinka, z ktorého ju spustíš.

## Príkazy

| Príkaz | Čo robí |
|---|---|
| `chod <lokalita>` | prejde do susednej lokality |
| `preskumaj` | znova vypíše, kde si |
| `preskumaj <vec>` | popíše predmet |
| `vezmi <predmet>` | zoberie predmet |
| `poloz <predmet>` | položí predmet |
| `pouzi <predmet> <cieľ>` | použije predmet, napr. kľúč na dvere |
| `hovor <postava>` | porozpráva sa s postavou |
| `daj <predmet> <postava>` | dá predmet postave |
| `inventar` | vypíše, čo máš pri sebe |
| `uloz <názov>` | uloží hru do priečinka `ulozene` |
| `nahraj <názov>` | nahrá uloženú hru |
| `pomoc` | vypíše príkazy |
| `koniec` | ukončí hru |

Predmety a postavy sa píšu bez diakritiky a jedným slovom: `energetak`, `kluc`, `karta`, `dvere`, `turniket`, `adam`, `vratnicka`.
Napríklad `vezmi energetak` alebo `hovor adam`.

## Ako je hra spravená

- `svet.txt` obsahuje celý svet hry: lokality, prechody, predmety, postavy a texty.
- `src/main/java/org/example` obsahuje kód hry, hlavná slučka a príkazy sú v triede `Hra`.
- `src/test/java/testy` obsahuje testy v JUnit 5. Spustíš ich v IntelliJ alebo príkazom `mvn test`.

## Autori

- Svoboda-Michal - Michal Svoboda
- artemiy-work - Artemii Sosnitskyi
- Luhovy - Andrii Yuriichuk
