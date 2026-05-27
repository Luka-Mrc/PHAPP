package rs.ftn.sbz.poker.model;

import java.util.ArrayList;
import java.util.List;

/** Zajednicke karte na stolu i trenutna faza. */
public class Board {

    private List<Card> cards;
    private Street street;

    public Board() {
    }

    public Board(List<Card> cards, Street street) {
        this.cards = cards;
        this.street = street;
    }

    /** Pomocni konstruktor: Board.of(Street.TURN, "Ah", "7d", "2c", "Kc"). */
    public static Board of(Street street, String... cards) {
        List<Card> list = new ArrayList<>();
        for (String c : cards) {
            list.add(Card.of(c));
        }
        return new Board(list, street);
    }

    public List<Card> getCards() {
        return cards;
    }

    public void setCards(List<Card> cards) {
        this.cards = cards;
    }

    public Street getStreet() {
        return street;
    }

    public void setStreet(Street street) {
        this.street = street;
    }

    @Override
    public String toString() {
        return "Board{" + cards + ", " + street + "}";
    }
}
