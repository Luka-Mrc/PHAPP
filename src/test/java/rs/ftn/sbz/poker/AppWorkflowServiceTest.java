package rs.ftn.sbz.poker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import rs.ftn.sbz.poker.api.PokerAdvisorService;
import rs.ftn.sbz.poker.api.dto.ActionRequest;
import rs.ftn.sbz.poker.api.dto.AdviceRequest;
import rs.ftn.sbz.poker.api.dto.AdviceResponse;
import rs.ftn.sbz.poker.api.dto.AlertRequest;
import rs.ftn.sbz.poker.api.dto.OpponentProfileRequest;
import rs.ftn.sbz.poker.api.dto.PlayedHandRequest;
import rs.ftn.sbz.poker.api.dto.PotEventRequest;
import rs.ftn.sbz.poker.api.dto.ProfileRequest;
import rs.ftn.sbz.poker.app.PokerAdvisorApplication;
import rs.ftn.sbz.poker.appapi.dto.AdviceRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AlertRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AppRunResponse;
import rs.ftn.sbz.poker.appapi.dto.ProfileRunRequest;
import rs.ftn.sbz.poker.appapi.dto.ReportSummaryResponse;
import rs.ftn.sbz.poker.appapi.dto.SessionRequest;
import rs.ftn.sbz.poker.appapi.dto.SessionResponse;
import rs.ftn.sbz.poker.appapi.dto.StrategyTemplateRequest;
import rs.ftn.sbz.poker.appapi.model.StrategyTemplateType;
import rs.ftn.sbz.poker.appapi.repository.AppRunRepository;
import rs.ftn.sbz.poker.appapi.repository.PokerSessionRepository;
import rs.ftn.sbz.poker.appapi.repository.StrategyTemplateRepository;
import rs.ftn.sbz.poker.appapi.service.AppWorkflowService;
import rs.ftn.sbz.poker.appapi.service.ReportService;
import rs.ftn.sbz.poker.appapi.service.SessionService;
import rs.ftn.sbz.poker.appapi.service.StrategyTemplateService;
import rs.ftn.sbz.poker.model.ActionType;
import rs.ftn.sbz.poker.model.Confidence;
import rs.ftn.sbz.poker.model.PositionType;
import rs.ftn.sbz.poker.model.ProfileType;
import rs.ftn.sbz.poker.model.Street;

@SpringBootTest(classes = PokerAdvisorApplication.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:appworkflow;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=none"
})
class AppWorkflowServiceTest {

    @Autowired
    private PokerAdvisorService advisorService;

    @Autowired
    private AppWorkflowService workflowService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private StrategyTemplateService templateService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private AppRunRepository runRepository;

    @Autowired
    private StrategyTemplateRepository templateRepository;

    @Autowired
    private PokerSessionRepository sessionRepository;

    @BeforeEach
    void cleanDatabase() {
        runRepository.deleteAll();
        templateRepository.deleteAll();
        sessionRepository.deleteAll();
    }

    @Test
    void adviceWorkflowPersistsRunAndAppliesTemplateOnlyInAppLayer() {
        SessionResponse session = createSession("Demo");
        StrategyTemplateRequest template = new StrategyTemplateRequest();
        template.name = "3x value raise";
        template.type = StrategyTemplateType.VALUE_RAISE_MULTIPLIER;
        template.value = 3.0;
        template.priority = 1;
        templateService.create(template);

        AdviceResponse stateless = advisorService.recommend(markoAdvice());
        assertEquals(250.0, stateless.recommendation.getSize(), 0.001);

        AdviceRunRequest runRequest = new AdviceRunRequest();
        runRequest.sessionId = session.id;
        runRequest.label = "Marko vs Petar";
        runRequest.payload = markoAdvice();

        AppRunResponse run = workflowService.executeAdvice(runRequest);

        assertEquals("RAISE", run.response.path("recommendation").path("action").asText());
        assertEquals(300.0, run.response.path("recommendation").path("size").asDouble(), 0.001);
        assertEquals(1, run.appliedTemplates.size());
        assertEquals(1, runRepository.findAll().size());
    }

    @Test
    void profileAndAlertRunsAreIncludedInReportSummary() {
        SessionResponse session = createSession("Report demo");

        ProfileRunRequest profileRun = new ProfileRunRequest();
        profileRun.sessionId = session.id;
        profileRun.label = "Villain stats";
        profileRun.payload = profileRequest();
        workflowService.executeProfile(profileRun);

        AlertRunRequest alertRun = new AlertRunRequest();
        alertRun.sessionId = session.id;
        alertRun.label = "Heater";
        alertRun.payload = heaterRequest();
        workflowService.executeAlerts(alertRun);

        ReportSummaryResponse summary = reportService.summary(session.id);

        assertEquals(2, summary.totalRuns);
        assertEquals(1, summary.profileRuns);
        assertEquals(1, summary.alertRuns);
        assertEquals(1L, summary.alerts.get("HEATER_ALERT"));
        assertTrue(summary.players.contains("Villain"));
        assertTrue(summary.players.contains("self"));
    }

    private SessionResponse createSession(String name) {
        SessionRequest request = new SessionRequest();
        request.name = name;
        return sessionService.create(request);
    }

    private AdviceRequest markoAdvice() {
        AdviceRequest request = new AdviceRequest();
        request.hero = "Marko";
        request.holeCards = List.of("As", "Ks");
        request.boardCards = List.of("Ah", "7d", "2c", "Kc");
        request.street = Street.TURN;
        request.position = PositionType.BUTTON;
        request.pot = 100;
        request.stack = 1500;
        request.activePlayers = 2;

        ActionRequest action = new ActionRequest();
        action.player = "Petar";
        action.type = ActionType.RAISE;
        action.size = 80;
        action.street = Street.TURN;
        action.potBefore = 100;
        request.actions = List.of(action);

        OpponentProfileRequest profile = new OpponentProfileRequest();
        profile.player = "Petar";
        profile.type = ProfileType.TAG;
        profile.confidence = Confidence.HIGH;
        request.opponentProfiles = List.of(profile);
        return request;
    }

    private ProfileRequest profileRequest() {
        ProfileRequest request = new ProfileRequest();
        request.player = "Villain";
        List<PlayedHandRequest> hands = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            PlayedHandRequest hand = new PlayedHandRequest();
            hand.player = "Villain";
            hand.voluntaryPutIn = i < 20;
            hand.preflopRaise = i < 14;
            hand.threeBet = i < 5;
            hands.add(hand);
        }
        request.playedHands = hands;
        return request;
    }

    private AlertRequest heaterRequest() {
        AlertRequest request = new AlertRequest();
        List<PotEventRequest> wins = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            PotEventRequest win = new PotEventRequest();
            win.player = "self";
            win.amount = 120;
            win.timestamp = i * 5L * 60L * 1000L;
            wins.add(win);
        }
        request.wins = wins;
        return request;
    }
}
