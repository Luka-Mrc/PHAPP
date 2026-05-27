package rs.ftn.sbz.poker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.time.SessionPseudoClock;

import rs.ftn.sbz.poker.event.CoolerAlert;
import rs.ftn.sbz.poker.event.HeaterAlert;
import rs.ftn.sbz.poker.event.PlayerAction;
import rs.ftn.sbz.poker.event.PotLost;
import rs.ftn.sbz.poker.event.PotWon;
import rs.ftn.sbz.poker.event.ShowdownEvent;
import rs.ftn.sbz.poker.event.SuspiciousBehaviorAlert;
import rs.ftn.sbz.poker.event.TiltAlert;
import rs.ftn.sbz.poker.model.ActionType;
import rs.ftn.sbz.poker.model.BluffFrequencyAnomaly;
import rs.ftn.sbz.poker.model.PlayerStat;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rs.ftn.sbz.poker.TestSupport.exists;

/** CEP: temporalna pravila nad tokom dogadjaja (pseudo clock). */
class CepTest {

    private KieSession session;
    private SessionPseudoClock clock;

    @BeforeEach
    void setUp() {
        KieContainer kc = KieServices.get().getKieClasspathContainer();
        session = kc.newKieSession("cepSession");
        clock = session.getSessionClock();
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.dispose();
        }
    }

    @Test
    @DisplayName("Veliki gubitak + 3 atipicne akcije u 15 min -> TILT_ALERT")
    void detectsTiltAfterBigLoss() {
        session.insert(new PotLost("self", 200, clock.getCurrentTime()));
        for (int i = 0; i < 3; i++) {
            clock.advanceTime(3, TimeUnit.MINUTES);
            session.insert(new PlayerAction("self", ActionType.RAISE, 100, true, 2000, clock.getCurrentTime()));
        }
        session.fireAllRules();

        assertTrue(exists(session, TiltAlert.class), "Ocekivan TILT_ALERT");
    }

    @Test
    @DisplayName("Bez atipicnih akcija nakon gubitka -> nema tilt-a")
    void noTiltWhenActionsAreNormal() {
        session.insert(new PotLost("self", 200, clock.getCurrentTime()));
        for (int i = 0; i < 3; i++) {
            clock.advanceTime(3, TimeUnit.MINUTES);
            session.insert(new PlayerAction("self", ActionType.CALL, 20, false, 5000, clock.getCurrentTime()));
        }
        session.fireAllRules();

        assertFalse(exists(session, TiltAlert.class));
    }

    @Test
    @DisplayName("3 velika dobitka u 30 min -> HEATER_ALERT")
    void detectsHeater() {
        for (int i = 0; i < 3; i++) {
            session.insert(new PotWon("self", 120, clock.getCurrentTime()));
            clock.advanceTime(5, TimeUnit.MINUTES);
        }
        session.fireAllRules();

        assertTrue(exists(session, HeaterAlert.class), "Ocekivan HEATER_ALERT");
    }

    @Test
    @DisplayName("3 velika gubitka u 30 min -> COOLER_ALERT")
    void detectsCooler() {
        for (int i = 0; i < 3; i++) {
            session.insert(new PotLost("self", 120, clock.getCurrentTime()));
            clock.advanceTime(5, TimeUnit.MINUTES);
        }
        session.fireAllRules();

        assertTrue(exists(session, CoolerAlert.class), "Ocekivan COOLER_ALERT");
    }

    @Test
    @DisplayName("20 brzih odluka (<1.5s) -> SUSPICIOUS_BEHAVIOR")
    void detectsBotLikeBehavior() {
        for (int i = 0; i < 20; i++) {
            clock.advanceTime(10, TimeUnit.SECONDS);
            session.insert(new PlayerAction("bot", ActionType.CALL, 10, false, 1000, clock.getCurrentTime()));
        }
        session.fireAllRules();

        assertTrue(exists(session, SuspiciousBehaviorAlert.class), "Ocekivan SUSPICIOUS_BEHAVIOR");
    }

    @Test
    @DisplayName("4 blefa u poslednjih 6 showdown-a -> BluffFrequencyAnomaly")
    void detectsBluffFrequencyAnomaly() {
        for (int i = 0; i < 6; i++) {
            clock.advanceTime(1, TimeUnit.MINUTES);
            session.insert(new ShowdownEvent("fish", i < 4, clock.getCurrentTime()));
        }
        session.fireAllRules();

        assertTrue(exists(session, BluffFrequencyAnomaly.class), "Ocekivan BluffFrequencyAnomaly");
    }

    @Test
    @DisplayName("VPIP_RECENT vs VPIP razlika >= 10 -> OPPONENT_STYLE_SHIFT")
    void detectsOpponentStyleShift() {
        session.insert(new PlayerStat("villain", "VPIP", 20));
        session.insert(new PlayerStat("villain", "VPIP_RECENT", 35));
        session.fireAllRules();

        assertTrue(exists(session, rs.ftn.sbz.poker.event.OpponentStyleShift.class),
                "Ocekivan OPPONENT_STYLE_SHIFT");
    }
}
