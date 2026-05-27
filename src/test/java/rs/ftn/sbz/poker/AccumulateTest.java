package rs.ftn.sbz.poker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import rs.ftn.sbz.poker.model.Action;
import rs.ftn.sbz.poker.model.ActionType;
import rs.ftn.sbz.poker.model.PlayedHand;
import rs.ftn.sbz.poker.model.Player;
import rs.ftn.sbz.poker.model.PlayerStat;
import rs.ftn.sbz.poker.model.Street;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static rs.ftn.sbz.poker.TestSupport.facts;

/** Accumulate: racunanje VPIP, PFR, 3-bet%, AF i broja ruku. */
class AccumulateTest {

    private KieSession session;

    @BeforeEach
    void setUp() {
        KieContainer kc = KieServices.get().getKieClasspathContainer();
        session = kc.newKieSession("decisionSession");
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.dispose();
        }
    }

    @Test
    @DisplayName("100 ruku -> VPIP 20, PFR 14, 3-bet 5, AF 2.8")
    void computesOpponentStatistics() {
        // 100 odigranih ruku: 20 VPIP, 14 PFR, 5 3-bet
        for (int i = 0; i < 100; i++) {
            session.insert(new PlayedHand("Villain", i < 20, i < 14, i < 5));
        }
        // Akcije: 28 agresivnih, 10 call -> AF = 2.8
        for (int i = 0; i < 28; i++) {
            session.insert(new Action("Villain", ActionType.RAISE, 10, Street.PREFLOP));
        }
        for (int i = 0; i < 10; i++) {
            session.insert(new Action("Villain", ActionType.CALL, 10, Street.PREFLOP));
        }
        session.insert(new Player("Villain"));

        session.fireAllRules();

        assertEquals(20.0, stat("VPIP"), 0.001);
        assertEquals(14.0, stat("PFR"), 0.001);
        assertEquals(5.0, stat("THREE_BET"), 0.001);
        assertEquals(2.8, stat("AF"), 0.001);
        assertEquals(100.0, stat("HANDS"), 0.001);
    }

    private double stat(String name) {
        return facts(session, PlayerStat.class).stream()
                .filter(s -> s.getName().equals(name))
                .map(PlayerStat::getValue)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Nema statistike " + name));
    }
}
