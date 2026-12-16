package org.example;

// chyba, ktorej text sa vypíše hráčovi
public class ExceptionChyba extends Exception {
    public ExceptionChyba(String sprava) {
        super(sprava);
    }
}
