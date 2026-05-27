package rs.ftn.sbz.poker.model;

/** Boja karte. Simboli: h (herc), d (karo), c (tref), s (pik). */
public enum Suit {
    HEARTS('h'), DIAMONDS('d'), CLUBS('c'), SPADES('s');

    private final char symbol;

    Suit(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public static Suit fromSymbol(char c) {
        char lc = Character.toLowerCase(c);
        for (Suit s : values()) {
            if (s.symbol == lc) {
                return s;
            }
        }
        throw new IllegalArgumentException("Nepoznata boja: " + c);
    }
}
