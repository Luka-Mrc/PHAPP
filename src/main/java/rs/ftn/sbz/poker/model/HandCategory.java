package rs.ftn.sbz.poker.model;

/** Kategorija jacine ruke, poredjana po snazi (strength). */
public enum HandCategory {
    HIGH_CARD(0),
    PAIR(1),
    TWO_PAIR(2),
    TWO_PAIR_TOP_TWO(3),
    THREE_OF_A_KIND(4),
    STRAIGHT(5),
    FLUSH(6),
    FULL_HOUSE(7),
    QUADS(8),
    STRAIGHT_FLUSH(9),
    ROYAL_FLUSH(10);

    private final int strength;

    HandCategory(int strength) {
        this.strength = strength;
    }

    public int getStrength() {
        return strength;
    }
}
