package rs.ftn.sbz.poker.util;

import rs.ftn.sbz.poker.model.Board;
import rs.ftn.sbz.poker.model.BoardTexture;
import rs.ftn.sbz.poker.model.Card;
import rs.ftn.sbz.poker.model.Suit;
import rs.ftn.sbz.poker.model.TextureType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Klasifikuje teksturu board-a u DRY / SEMI_WET / WET uz dodatne oznake. */
public final class BoardTextureClassifier {

    private BoardTextureClassifier() {
    }

    public static BoardTexture classify(Board board) {
        List<Card> cards = board.getCards();

        Map<Suit, Integer> suitCount = new EnumMap<>(Suit.class);
        int[] rankCount = new int[15];
        for (Card c : cards) {
            suitCount.merge(c.getSuit(), 1, Integer::sum);
            rankCount[c.getValue()]++;
        }

        int distinctSuits = suitCount.size();
        int maxSuit = 0;
        for (int n : suitCount.values()) {
            maxSuit = Math.max(maxSuit, n);
        }

        boolean monotone = distinctSuits == 1;
        boolean twoTone = distinctSuits == 2;
        boolean paired = false;
        for (int v = 2; v <= 14; v++) {
            if (rankCount[v] >= 2) {
                paired = true;
                break;
            }
        }
        boolean flushDrawPossible = maxSuit >= 2;

        List<Integer> ranks = new ArrayList<>();
        for (int v = 14; v >= 2; v--) {
            if (rankCount[v] > 0) {
                ranks.add(v);
            }
        }
        boolean connected = false;
        for (int i = 0; i + 1 < ranks.size(); i++) {
            if (ranks.get(i) - ranks.get(i + 1) <= 2) {
                connected = true;
                break;
            }
        }

        TextureType type;
        if (monotone || maxSuit >= 3) {
            type = TextureType.WET;
        } else if (flushDrawPossible || connected) {
            type = TextureType.SEMI_WET;
        } else {
            type = TextureType.DRY;
        }

        return new BoardTexture(type, flushDrawPossible, paired, monotone, twoTone, connected);
    }
}
