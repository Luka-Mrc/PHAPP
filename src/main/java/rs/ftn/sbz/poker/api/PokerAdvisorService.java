package rs.ftn.sbz.poker.api;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.time.SessionPseudoClock;
import org.springframework.stereotype.Service;

import rs.ftn.sbz.poker.api.dto.ActionRequest;
import rs.ftn.sbz.poker.api.dto.AdviceRequest;
import rs.ftn.sbz.poker.api.dto.AdviceResponse;
import rs.ftn.sbz.poker.api.dto.AlertRequest;
import rs.ftn.sbz.poker.api.dto.AlertResponse;
import rs.ftn.sbz.poker.api.dto.PlayedHandRequest;
import rs.ftn.sbz.poker.api.dto.PlayerActionEventRequest;
import rs.ftn.sbz.poker.api.dto.PlayerStatRequest;
import rs.ftn.sbz.poker.api.dto.PotEventRequest;
import rs.ftn.sbz.poker.api.dto.ProfileRequest;
import rs.ftn.sbz.poker.api.dto.ProfileResponse;
import rs.ftn.sbz.poker.api.dto.ShowdownEventRequest;
import rs.ftn.sbz.poker.event.CoolerAlert;
import rs.ftn.sbz.poker.event.HeaterAlert;
import rs.ftn.sbz.poker.event.OpponentStyleShift;
import rs.ftn.sbz.poker.event.PlayerAction;
import rs.ftn.sbz.poker.event.PotLost;
import rs.ftn.sbz.poker.event.PotWon;
import rs.ftn.sbz.poker.event.ShowdownEvent;
import rs.ftn.sbz.poker.event.SuspiciousBehaviorAlert;
import rs.ftn.sbz.poker.event.TiltAlert;
import rs.ftn.sbz.poker.model.Action;
import rs.ftn.sbz.poker.model.BluffFrequencyAnomaly;
import rs.ftn.sbz.poker.model.Board;
import rs.ftn.sbz.poker.model.BoardTexture;
import rs.ftn.sbz.poker.model.Card;
import rs.ftn.sbz.poker.model.Draw;
import rs.ftn.sbz.poker.model.Hand;
import rs.ftn.sbz.poker.model.HandStrength;
import rs.ftn.sbz.poker.model.OpponentProfile;
import rs.ftn.sbz.poker.model.Player;
import rs.ftn.sbz.poker.model.PlayerStat;
import rs.ftn.sbz.poker.model.PlayedHand;
import rs.ftn.sbz.poker.model.Position;
import rs.ftn.sbz.poker.model.Pot;
import rs.ftn.sbz.poker.model.PotOdds;
import rs.ftn.sbz.poker.model.Recommendation;
import rs.ftn.sbz.poker.model.SituationCategory;
import rs.ftn.sbz.poker.model.Stack;
import rs.ftn.sbz.poker.model.StackToPotRatio;
import rs.ftn.sbz.poker.model.Street;
import rs.ftn.sbz.poker.model.TableState;

@Service
public class PokerAdvisorService {

    private final KieContainer kieContainer;

    public PokerAdvisorService(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    public AdviceResponse recommend(AdviceRequest request) {
        validateAdvice(request);
        KieSession session = kieContainer.newKieSession("decisionSession");
        try {
            insertAdviceFacts(session, request);
            session.fireAllRules();
            return toAdviceResponse(session, request.hero);
        } finally {
            session.dispose();
        }
    }

    public ProfileResponse profile(ProfileRequest request) {
        if (isBlank(request.player)) {
            throw new IllegalArgumentException("player je obavezan");
        }
        KieSession session = kieContainer.newKieSession("decisionSession");
        try {
            session.insert(new Player(request.player));
            insertPlayedHands(session, safe(request.playedHands));
            insertActions(session, safe(request.actions));
            insertStats(session, safe(request.playerStats));
            session.fireAllRules();

            ProfileResponse response = new ProfileResponse();
            response.profile = firstForPlayer(session, OpponentProfile.class, request.player);
            response.playerStats = statsByPlayer(session);
            return response;
        } finally {
            session.dispose();
        }
    }

    public AlertResponse alerts(AlertRequest request) {
        KieSession session = kieContainer.newKieSession("cepSession");
        try {
            insertStats(session, safe(request.playerStats));
            SessionPseudoClock clock = session.getSessionClock();
            List<TimedInsert> inserts = new ArrayList<>();
            for (PotEventRequest win : safe(request.wins)) {
                inserts.add(new TimedInsert(win.timestamp, new PotWon(defaultPlayer(win.player), win.amount, win.timestamp)));
            }
            for (PotEventRequest loss : safe(request.losses)) {
                inserts.add(new TimedInsert(loss.timestamp, new PotLost(defaultPlayer(loss.player), loss.amount, loss.timestamp)));
            }
            for (PlayerActionEventRequest action : safe(request.actions)) {
                inserts.add(new TimedInsert(action.timestamp, new PlayerAction(
                        action.player, action.type, action.size, action.atypicalForPlayer,
                        action.decisionMillis, action.timestamp)));
            }
            for (ShowdownEventRequest showdown : safe(request.showdowns)) {
                inserts.add(new TimedInsert(showdown.timestamp,
                        new ShowdownEvent(showdown.player, showdown.bluff, showdown.timestamp)));
            }
            inserts.sort(Comparator.comparingLong(TimedInsert::timestamp));
            for (TimedInsert insert : inserts) {
                advanceClock(clock, insert.timestamp());
                session.insert(insert.fact());
            }
            session.fireAllRules();
            return toAlertResponse(session);
        } finally {
            session.dispose();
        }
    }

    private void insertAdviceFacts(KieSession session, AdviceRequest request) {
        Set<String> players = new HashSet<>();
        players.add(request.hero);

        session.insert(new Hand(request.hero, cards(request.holeCards)));
        session.insert(new Board(cards(request.boardCards), request.street));
        session.insert(new Position(request.hero, request.position));
        session.insert(new Pot(request.pot));
        session.insert(new Stack(request.hero, request.stack));
        session.insert(new TableState(request.activePlayers));

        for (ActionRequest action : safe(request.actions)) {
            session.insert(toAction(action));
            if (!isBlank(action.player)) {
                players.add(action.player);
            }
        }
        for (var profile : safe(request.opponentProfiles)) {
            session.insert(new OpponentProfile(profile.player, profile.type, profile.confidence));
            players.add(profile.player);
        }
        insertPlayedHands(session, safe(request.playedHands));
        for (PlayedHandRequest playedHand : safe(request.playedHands)) {
            players.add(playedHand.player);
        }
        insertStats(session, safe(request.playerStats));
        for (PlayerStatRequest stat : safe(request.playerStats)) {
            players.add(stat.player);
        }
        for (String player : safe(request.bluffAnomalyPlayers)) {
            session.insert(new BluffFrequencyAnomaly(player));
            players.add(player);
        }
        for (String player : players) {
            if (!isBlank(player) && !player.equals(request.hero)) {
                session.insert(new Player(player));
            }
        }
    }

    private AdviceResponse toAdviceResponse(KieSession session, String hero) {
        AdviceResponse response = new AdviceResponse();
        response.recommendation = firstForPlayer(session, Recommendation.class, hero);
        response.handStrength = firstForPlayer(session, HandStrength.class, hero);
        response.draws = facts(session, Draw.class).stream()
                .filter(draw -> hero.equals(draw.getPlayer()))
                .toList();
        response.boardTexture = first(session, BoardTexture.class);
        response.potOdds = first(session, PotOdds.class);
        response.stackToPotRatio = firstForPlayer(session, StackToPotRatio.class, hero);
        response.situation = firstForPlayer(session, SituationCategory.class, hero);
        response.opponentProfiles = facts(session, OpponentProfile.class);
        response.playerStats = statsByPlayer(session);
        return response;
    }

    private AlertResponse toAlertResponse(KieSession session) {
        AlertResponse response = new AlertResponse();
        response.tiltAlerts = facts(session, TiltAlert.class);
        response.heaterAlerts = facts(session, HeaterAlert.class);
        response.coolerAlerts = facts(session, CoolerAlert.class);
        response.suspiciousBehaviorAlerts = facts(session, SuspiciousBehaviorAlert.class);
        response.opponentStyleShifts = facts(session, OpponentStyleShift.class);
        response.bluffFrequencyAnomalies = facts(session, BluffFrequencyAnomaly.class);
        return response;
    }

    private void insertPlayedHands(KieSession session, List<PlayedHandRequest> playedHands) {
        for (PlayedHandRequest playedHand : playedHands) {
            session.insert(new PlayedHand(
                    playedHand.player,
                    playedHand.voluntaryPutIn,
                    playedHand.preflopRaise,
                    playedHand.threeBet,
                    playedHand.facedThreeBet,
                    playedHand.foldedToThreeBet,
                    playedHand.continuationBetOpportunity,
                    playedHand.continuationBet,
                    playedHand.wentToShowdown));
        }
    }

    private void insertActions(KieSession session, List<ActionRequest> actions) {
        for (ActionRequest action : actions) {
            session.insert(toAction(action));
        }
    }

    private void insertStats(KieSession session, List<PlayerStatRequest> stats) {
        for (PlayerStatRequest stat : stats) {
            session.insert(new PlayerStat(stat.player, stat.name, stat.value));
        }
    }

    private Action toAction(ActionRequest request) {
        return new Action(request.player, request.type, request.size, request.street, request.voluntary, request.potBefore);
    }

    private Map<String, Double> statsByPlayer(KieSession session) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (PlayerStat stat : facts(session, PlayerStat.class)) {
            result.put(stat.getPlayer() + "." + stat.getName(), stat.getValue());
        }
        return result;
    }

    private void validateAdvice(AdviceRequest request) {
        if (isBlank(request.hero)) {
            throw new IllegalArgumentException("hero je obavezan");
        }
        if (request.holeCards == null || request.holeCards.size() != 2) {
            throw new IllegalArgumentException("holeCards mora imati tacno 2 karte");
        }
        if (request.street == null) {
            request.street = inferStreet(request.boardCards);
        }
        if (request.position == null) {
            throw new IllegalArgumentException("position je obavezna");
        }
        if (request.pot <= 0) {
            throw new IllegalArgumentException("pot mora biti veci od 0");
        }
        validateBoardSize(request.street, request.boardCards);
        Set<Card> unique = new HashSet<>();
        for (Card card : cards(request.holeCards)) {
            if (!unique.add(card)) {
                throw new IllegalArgumentException("duplirana karta: " + card);
            }
        }
        for (Card card : cards(request.boardCards)) {
            if (!unique.add(card)) {
                throw new IllegalArgumentException("duplirana karta: " + card);
            }
        }
    }

    private Street inferStreet(List<String> boardCards) {
        int count = boardCards == null ? 0 : boardCards.size();
        return switch (count) {
            case 0 -> Street.PREFLOP;
            case 3 -> Street.FLOP;
            case 4 -> Street.TURN;
            case 5 -> Street.RIVER;
            default -> throw new IllegalArgumentException("street nije zadat, a broj board karata nije validan: " + count);
        };
    }

    private void validateBoardSize(Street street, List<String> boardCards) {
        int count = boardCards == null ? 0 : boardCards.size();
        int expected = switch (street) {
            case PREFLOP -> 0;
            case FLOP -> 3;
            case TURN -> 4;
            case RIVER -> 5;
        };
        if (count != expected) {
            throw new IllegalArgumentException("za " + street + " board mora imati " + expected + " karata");
        }
    }

    private List<Card> cards(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream().map(Card::of).toList();
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }

    private void advanceClock(SessionPseudoClock clock, long targetTimestamp) {
        long current = clock.getCurrentTime();
        if (targetTimestamp > current) {
            clock.advanceTime(targetTimestamp - current, TimeUnit.MILLISECONDS);
        }
    }

    private String defaultPlayer(String player) {
        return isBlank(player) ? "self" : player;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private <T> List<T> facts(KieSession session, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Object object : session.getObjects(type::isInstance)) {
            result.add(type.cast(object));
        }
        return result;
    }

    private <T> T first(KieSession session, Class<T> type) {
        List<T> all = facts(session, type);
        return all.isEmpty() ? null : all.get(0);
    }

    private <T> T firstForPlayer(KieSession session, Class<T> type, String player) {
        for (T fact : facts(session, type)) {
            if (fact instanceof Recommendation recommendation && player.equals(recommendation.getPlayer())) {
                return fact;
            }
            if (fact instanceof HandStrength handStrength && player.equals(handStrength.getPlayer())) {
                return fact;
            }
            if (fact instanceof StackToPotRatio spr && player.equals(spr.getPlayer())) {
                return fact;
            }
            if (fact instanceof SituationCategory situation && player.equals(situation.getPlayer())) {
                return fact;
            }
            if (fact instanceof OpponentProfile profile && player.equals(profile.getPlayer())) {
                return fact;
            }
        }
        return null;
    }

    private record TimedInsert(long timestamp, Object fact) {
    }
}
