package org.example;

// jeden príkaz hry, arg je text za názvom príkazu
public interface Prikaz {
    void vykonaj(String arg) throws ExceptionChyba;
}
