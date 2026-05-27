package rs.ftn.sbz.poker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import rs.ftn.sbz.poker.model.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rs.ftn.sbz.poker.TestSupport.first;

/** Forward chaining: Hand+Board -> atomski zakljucci -> situacija -> preporuka. */
class ForwardChainingTest {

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
    @DisplayName("Primer iz specifikacije: Marko (As Ks) na Ah 7d 2c Kc -> RAISE ~250")
    void markoExampleProducesRaiseForValue() {
        session.insert(Hand.of("Marko", "As", "Ks"));
        session.insert(Board.of(Street.TURN, "Ah", "7d", "2c", "Kc"));
        session.insert(new Position("Marko", PositionType.BUTTON));
        session.insert(new Pot(100));
        session.insert(new Stack("Marko", 1500));
        session.insert(new Stack("Petar", 1200));
        session.insert(new Action("Petar", ActionType.RAISE, 80, Street.TURN));
        session.insert(new OpponentProfile("Petar", ProfileType.TAG, Confidence.HIGH));

        session.fireAllRules();

        // Nivo 1
        assertEquals(HandCategory.TWO_PAIR_TOP_TWO, first(session, HandStrength.class).getCategory());
        BoardTexture texture = first(session, BoardTexture.class);
        assertEquals(TextureType.SEMI_WET, texture.getType());
        assertTrue(texture.isFlushDrawPossible(), "Dve karte iste boje -> flush draw moguc");
        assertEquals(0.31, first(session, PotOdds.class).getRequiredEquity(), 0.01);

        // Nivo 2
        assertEquals(SpotType.STRONG_VALUE_SPOT, first(session, SituationCategory.class).getType());

        // Nivo 3
        Recommendation rec = first(session, Recommendation.class);
        assertEquals(ActionType.RAISE, rec.getAction());
        assertEquals(250.0, rec.getSize(), 0.001);
    }

    @Test
    @DisplayName("Slaba ruka bez draw-a protiv agresije TAG protivnika -> FOLD")
    void weakHandVersusAggressionProducesFold() {
        session.insert(Hand.of("Hero", "2h", "8s"));
        session.insert(Board.of(Street.FLOP, "Ah", "Kd", "Qc"));
        session.insert(new Position("Hero", PositionType.EARLY));
        session.insert(new Pot(60));
        session.insert(new Stack("Hero", 1000));
        session.insert(new Action("Villain", ActionType.RAISE, 45, Street.FLOP));
        session.insert(new OpponentProfile("Villain", ProfileType.TAG, Confidence.HIGH));

        session.fireAllRules();

        assertEquals(HandCategory.HIGH_CARD, first(session, HandStrength.class).getCategory());
        assertEquals(SpotType.FOLD_SPOT, first(session, SituationCategory.class).getType());
        assertEquals(ActionType.FOLD, first(session, Recommendation.class).getAction());
    }
}
