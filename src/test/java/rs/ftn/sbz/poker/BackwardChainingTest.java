package rs.ftn.sbz.poker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import rs.ftn.sbz.poker.model.Confidence;
import rs.ftn.sbz.poker.model.OpponentProfile;
import rs.ftn.sbz.poker.model.Player;
import rs.ftn.sbz.poker.model.PlayerStat;
import rs.ftn.sbz.poker.model.ProfileType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static rs.ftn.sbz.poker.TestSupport.first;

/** Backward chaining: klasifikacija profila protivnika preko isPlayerType upita. */
class BackwardChainingTest {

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
    @DisplayName("Petar: VPIP 17, PFR 14, AF 2.8, 620 ruku -> TAG, HIGH")
    void classifiesTagWithHighConfidence() {
        insertStats("Petar", 17, 14, 2.8, 620);
        session.fireAllRules();

        OpponentProfile profile = first(session, OpponentProfile.class);
        assertEquals(ProfileType.TAG, profile.getType());
        assertEquals(Confidence.HIGH, profile.getConfidence());
    }

    @Test
    @DisplayName("Tight i pasivan igrac sa 200 ruku -> NIT, HIGH")
    void classifiesNit() {
        insertStats("Mika", 8, 4, 1.0, 200);
        session.fireAllRules();

        OpponentProfile profile = first(session, OpponentProfile.class);
        assertEquals(ProfileType.NIT, profile.getType());
        assertEquals(Confidence.HIGH, profile.getConfidence());
    }

    @Test
    @DisplayName("Loose i agresivan igrac -> LAG")
    void classifiesLag() {
        insertStats("Zika", 30, 24, 3.2, 150);
        session.fireAllRules();

        assertEquals(ProfileType.LAG, first(session, OpponentProfile.class).getType());
    }

    private void insertStats(String player, double vpip, double pfr, double af, double hands) {
        session.insert(new PlayerStat(player, "VPIP", vpip));
        session.insert(new PlayerStat(player, "PFR", pfr));
        session.insert(new PlayerStat(player, "AF", af));
        session.insert(new PlayerStat(player, "HANDS", hands));
        session.insert(new Player(player));
    }
}
