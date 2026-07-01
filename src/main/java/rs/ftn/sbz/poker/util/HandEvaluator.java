package rs.ftn.sbz.poker.util;

import rs.ftn.sbz.poker.model.Board;
import rs.ftn.sbz.poker.model.Card;
import rs.ftn.sbz.poker.model.Hand;
import rs.ftn.sbz.poker.model.HandCategory;
import rs.ftn.sbz.poker.model.Suit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Evaluacija jacine 5-7 karata (hole + board) u {@link HandCategory}.
 * Logika je u Javi da bi DRL pravilo ostalo jednostavno (samo poziva evaluate()).
 */
public final class HandEvaluator {

    private HandEvaluator() {
    }

    public static HandCategory evaluate(Hand hand, Board board) {
        List<Card> all = new ArrayList<>(hand.getCards());
        all.addAll(board.getCards());
        return evaluate(all, board.getCards());
    }

    public static HandCategory evaluate(List<Card> all, List<Card> boardCards) {
        int[] rankCount = new int[15];
        Map<Suit, List<Integer>> bySuit = new EnumMap<>(Suit.class);
        for (Card c : all) {
            rankCount[c.getValue()]++;
            bySuit.computeIfAbsent(c.getSuit(), k -> new ArrayList<>()).add(c.getValue());
        }

        boolean flush = false;
        boolean royalFlush = false;
        List<Integer> flushRanks = null;
        for (List<Integer> ranks : bySuit.values()) {
            if (ranks.size() >= 5) {
                flush = true;
                flushRanks = ranks;
                royalFlush = royalFlush || hasRoyal(ranks);
            }
        }

        boolean straight = hasStraight(presence(rankCount));
        boolean straightFlush = false;
        if (flush) {
            boolean[] fp = new boolean[15];
            for (int v : flushRanks) {
                fp[v] = true;
            }
            straightFlush = hasStraight(fp);
        }

        int quads = 0;
        int trips = 0;
        List<Integer> pairRanks = new ArrayList<>();
        for (int v = 14; v >= 2; v--) {
            if (rankCount[v] == 4) {
                quads++;
            } else if (rankCount[v] == 3) {
                trips++;
            } else if (rankCount[v] == 2) {
                pairRanks.add(v);
            }
        }
        int pairs = pairRanks.size();

        if (royalFlush) {
            return HandCategory.ROYAL_FLUSH;
        }
        if (straightFlush) {
            return HandCategory.STRAIGHT_FLUSH;
        }
        if (quads > 0) {
            return HandCategory.QUADS;
        }
        if (trips > 0 && (pairs > 0 || trips > 1)) {
            return HandCategory.FULL_HOUSE;
        }
        if (flush) {
            return HandCategory.FLUSH;
        }
        if (straight) {
            return HandCategory.STRAIGHT;
        }
        if (trips > 0) {
            return HandCategory.THREE_OF_A_KIND;
        }
        if (pairs >= 2) {
            if (isTopTwo(pairRanks.get(0), pairRanks.get(1), boardCards)) {
                return HandCategory.TWO_PAIR_TOP_TWO;
            }
            return HandCategory.TWO_PAIR;
        }
        if (pairs == 1) {
            return HandCategory.PAIR;
        }
        return HandCategory.HIGH_CARD;
    }

    private static boolean[] presence(int[] rankCount) {
        boolean[] p = new boolean[15];
        for (int v = 2; v <= 14; v++) {
            p[v] = rankCount[v] > 0;
        }
        return p;
    }

    /** 5 uzastopnih vrednosti, ukljucujuci wheel A-2-3-4-5. */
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

    private static boolean hasRoyal(List<Integer> ranks) {
        return ranks.contains(14)
                && ranks.contains(13)
                && ranks.contains(12)
                && ranks.contains(11)
                && ranks.contains(10);
    }

    /** Da li dva najjaca para korisnika odgovaraju dvema najvisim kartama na board-u. */
    private static boolean isTopTwo(int p1, int p2, List<Card> boardCards) {
        TreeSet<Integer> boardRanks = new TreeSet<>(Comparator.reverseOrder());
        for (Card c : boardCards) {
            boardRanks.add(c.getValue());
        }
        if (boardRanks.size() < 2) {
            return false;
        }
        Iterator<Integer> it = boardRanks.iterator();
        int top = it.next();
        int second = it.next();
        int hi = Math.max(p1, p2);
        int lo = Math.min(p1, p2);
        return hi == top && lo == second;
    }
}
