package rs.ftn.sbz.poker.appapi.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rs.ftn.sbz.poker.api.PokerAdvisorService;
import rs.ftn.sbz.poker.api.dto.AdviceResponse;
import rs.ftn.sbz.poker.api.dto.AlertResponse;
import rs.ftn.sbz.poker.api.dto.ProfileResponse;
import rs.ftn.sbz.poker.appapi.dto.AdviceRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AlertRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AppliedTemplateResponse;
import rs.ftn.sbz.poker.appapi.dto.AppRunResponse;
import rs.ftn.sbz.poker.appapi.dto.ProfileRunRequest;
import rs.ftn.sbz.poker.appapi.model.AppRunEntity;
import rs.ftn.sbz.poker.appapi.model.AppRunType;
import rs.ftn.sbz.poker.appapi.model.PokerSessionEntity;
import rs.ftn.sbz.poker.appapi.repository.AppRunRepository;
import rs.ftn.sbz.poker.appapi.repository.PokerSessionRepository;

@Service
public class AppWorkflowService {

    private static final TypeReference<List<AppliedTemplateResponse>> APPLIED_TEMPLATES =
            new TypeReference<>() {
            };

    private final PokerAdvisorService advisorService;
    private final StrategyTemplateService templateService;
    private final PokerSessionRepository sessionRepository;
    private final AppRunRepository runRepository;
    private final ObjectMapper objectMapper;

    public AppWorkflowService(PokerAdvisorService advisorService,
                              StrategyTemplateService templateService,
                              PokerSessionRepository sessionRepository,
                              AppRunRepository runRepository,
                              ObjectMapper objectMapper) {
        this.advisorService = advisorService;
        this.templateService = templateService;
        this.sessionRepository = sessionRepository;
        this.runRepository = runRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AppRunResponse executeAdvice(AdviceRunRequest request) {
        if (request == null || request.payload == null) {
            throw new IllegalArgumentException("payload je obavezan");
        }
        PokerSessionEntity session = requireSession(request.sessionId);
        AdviceResponse response = advisorService.recommend(request.payload);
        List<AppliedTemplateResponse> appliedTemplates = templateService.applyToAdvice(request.payload, response);
        return saveRun(session, AppRunType.ADVICE, request.label, request.payload, response, appliedTemplates);
    }

    @Transactional
    public AppRunResponse executeProfile(ProfileRunRequest request) {
        if (request == null || request.payload == null) {
            throw new IllegalArgumentException("payload je obavezan");
        }
        PokerSessionEntity session = requireSession(request.sessionId);
        ProfileResponse response = advisorService.profile(request.payload);
        return saveRun(session, AppRunType.PROFILE, request.label, request.payload, response, List.of());
    }

    @Transactional
    public AppRunResponse executeAlerts(AlertRunRequest request) {
        if (request == null || request.payload == null) {
            throw new IllegalArgumentException("payload je obavezan");
        }
        PokerSessionEntity session = requireSession(request.sessionId);
        AlertResponse response = advisorService.alerts(request.payload);
        return saveRun(session, AppRunType.ALERT, request.label, request.payload, response, List.of());
    }

    @Transactional(readOnly = true)
    public List<AppRunResponse> listRuns(String sessionId, AppRunType type, int limit) {
        PageRequest page = PageRequest.of(0, Math.max(1, Math.min(limit, 100)));
        List<AppRunEntity> runs;
        if (!isBlank(sessionId) && type != null) {
            runs = runRepository.findAllBySessionIdAndRunTypeOrderByCreatedAtDesc(sessionId, type, page);
        } else if (!isBlank(sessionId)) {
            runs = runRepository.findAllBySessionIdOrderByCreatedAtDesc(sessionId, page);
        } else if (type != null) {
            runs = runRepository.findAllByRunTypeOrderByCreatedAtDesc(type, page);
        } else {
            runs = runRepository.findAllByOrderByCreatedAtDesc(page);
        }
        return runs.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AppRunResponse getRun(String id) {
        return runRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("run nije pronadjen: " + id));
    }

    @Transactional
    public void deleteRun(String id) {
        if (!runRepository.existsById(id)) {
            throw new IllegalArgumentException("run nije pronadjen: " + id);
        }
        runRepository.deleteById(id);
    }

    private AppRunResponse saveRun(PokerSessionEntity session, AppRunType type, String label,
                                   Object request, Object response,
                                   List<AppliedTemplateResponse> appliedTemplates) {
        sessionRepository.save(session);
        AppRunEntity entity = new AppRunEntity(
                session.getId(),
                type,
                label,
                toJson(request),
                toJson(response),
                toJson(appliedTemplates));
        return toResponse(runRepository.save(entity));
    }

    private PokerSessionEntity requireSession(String sessionId) {
        if (isBlank(sessionId)) {
            throw new IllegalArgumentException("sessionId je obavezan");
        }
        PokerSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("sesija nije pronadjena: " + sessionId));
        session.setUpdatedAt(java.time.Instant.now());
        return session;
    }

    public AppRunResponse toResponse(AppRunEntity entity) {
        AppRunResponse response = new AppRunResponse();
        response.id = entity.getId();
        response.sessionId = entity.getSessionId();
        response.type = entity.getRunType();
        response.label = entity.getLabel();
        response.createdAt = entity.getCreatedAt();
        response.request = readTree(entity.getRequestJson());
        response.response = readTree(entity.getResponseJson());
        response.appliedTemplates = readAppliedTemplates(entity.getAppliedTemplatesJson());
        return response;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Neuspesna JSON serijalizacija", ex);
        }
    }

    private JsonNode readTree(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Neuspesno citanje sacuvanog JSON-a", ex);
        }
    }

    private List<AppliedTemplateResponse> readAppliedTemplates(String json) {
        try {
            return objectMapper.readValue(json, APPLIED_TEMPLATES);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Neuspesno citanje sacuvanih template-a", ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
