package rs.ftn.sbz.poker.model;

import java.util.Objects;

/** Jedna karta, npr. "As", "Td", "2c". */
public class Card {

    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    /** Parsira oznaku tipa "As", "Td", "9h". */
    public static Card of(String s) {
        if (s == null || s.length() < 2) {
            throw new IllegalArgumentException("Neispravna karta: " + s);
        }
        String rankPart = s.substring(0, s.length() - 1);
        char suitChar = s.charAt(s.length() - 1);
        return new Card(Rank.fromSymbol(rankPart), Suit.fromSymbol(suitChar));
    }

    public Rank getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }

    /** Numericka vrednost (2..14) - zgodno za poredjenje u pravilima. */
    public int getValue() {
        return rank.getValue();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card)) return false;
        Card card = (Card) o;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    @Override
    public String toString() {
        return rank.getSymbol() + String.valueOf(suit.getSymbol());
    }
}
