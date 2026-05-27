package rs.ftn.sbz.poker.model;

import java.util.Arrays;
import java.util.List;

/** Hole karte korisnika ili protivnika u trenutnoj ruci. */
public class Hand {

    private String player;
    private List<Card> cards;

    public Hand() {
    }

    public Hand(String player, List<Card> cards) {
        this.player = player;
        this.cards = cards;
    }

    public Hand(String player, Card c1, Card c2) {
        this(player, Arrays.asList(c1, c2));
    }

    /** Pomocni konstruktor: Hand.of("Marko", "As", "Ks"). */
    public static Hand of(String player, String c1, String c2) {
        return new Hand(player, Card.of(c1), Card.of(c2));
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public List<Card> getCards() {
        return cards;
    }

    public void setCards(List<Card> cards) {
        this.cards = cards;
    }

    @Override
    public String toString() {
        return "Hand{" + player + " " + cards + "}";
    }
}
