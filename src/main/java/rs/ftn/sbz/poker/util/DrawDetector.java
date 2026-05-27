package rs.ftn.sbz.poker.util;

import rs.ftn.sbz.poker.model.Board;
import rs.ftn.sbz.poker.model.Card;
import rs.ftn.sbz.poker.model.Draw;
import rs.ftn.sbz.poker.model.DrawType;
import rs.ftn.sbz.poker.model.Hand;
import rs.ftn.sbz.poker.model.Suit;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Detekcija flush draw-a i straight draw-ova (OESD / gutshot / combo). */
public final class DrawDetector {

    private DrawDetector() {
    }

    public static List<Draw> detect(Hand hand, Board board) {
        List<Card> all = new ArrayList<>(hand.getCards());
        all.addAll(board.getCards());

        List<DrawType> types = detectTypes(all);
        List<Draw> draws = new ArrayList<>();
        for (DrawType t : types) {
            draws.add(new Draw(hand.getPlayer(), t));
        }
        return draws;
    }

    static List<DrawType> detectTypes(List<Card> all) {
        List<DrawType> result = new ArrayList<>();

        Map<Suit, Integer> suitCount = new EnumMap<>(Suit.class);
        boolean[] present = new boolean[15];
        for (Card c : all) {
            suitCount.merge(c.getSuit(), 1, Integer::sum);
            present[c.getValue()] = true;
        }

        boolean flushMade = false;
        boolean flushDraw = false;
        for (int n : suitCount.values()) {
            if (n >= 5) {
                flushMade = true;
            } else if (n == 4) {
                flushDraw = true;
            }
        }
        if (flushDraw && !flushMade) {
            result.add(DrawType.FLUSH_DRAW);
        }

        boolean straightDrawPresent = false;
        if (!hasStraight(present)) {
            if (hasOpenEnded(present)) {
                result.add(DrawType.OPEN_ENDED_STRAIGHT_DRAW);
                straightDrawPresent = true;
            } else if (hasGutshot(present)) {
                result.add(DrawType.GUTSHOT);
                straightDrawPresent = true;
            }
        }

        if (flushDraw && !flushMade && straightDrawPresent) {
            result.add(DrawType.COMBO_DRAW);
        }
        return result;
    }

    private static boolean hasStraight(boolean[] present) {
        for (int high = 14; high >= 6; high--) {
            boolean ok = true;
            for (int k = 0; k < 5; k++) {
                if (!present[high - k]) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                return true;
            }
        }
        return present[14] && present[5] && present[4] && present[3] && present[2];
    }

    /** 4 uzastopne vrednosti otvorene na obe strane, npr. 5-6-7-8. */
    private static boolean hasOpenEnded(boolean[] present) {
        for (int lo = 3; lo + 3 <= 13; lo++) {
            if (present[lo] && present[lo + 1] && present[lo + 2] && present[lo + 3]) {
                return true;
            }
        }
        return false;
    }

    /** Bilo koji prozor od 5 uzastopnih sa tacno 4 prisutne vrednosti (jednostrani draw). */
    private static boolean hasGutshot(boolean[] present) {
        for (int lo = 2; lo + 4 <= 14; lo++) {
            int cnt = 0;
            for (int k = 0; k < 5; k++) {
                if (present[lo + k]) {
                    cnt++;
                }
            }
            if (cnt == 4) {
                return true;
            }
        }
        // wheel prozor A-2-3-4-5
        int wheel = 0;
        if (present[14]) wheel++;
        if (present[2]) wheel++;
        if (present[3]) wheel++;
        if (present[4]) wheel++;
        if (present[5]) wheel++;
        return wheel == 4;
    }
}
