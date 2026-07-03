package rs.ftn.sbz.poker.appapi.service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import rs.ftn.sbz.poker.appapi.dto.ReportSummaryResponse;
import rs.ftn.sbz.poker.appapi.model.AppRunEntity;
import rs.ftn.sbz.poker.appapi.model.AppRunType;
import rs.ftn.sbz.poker.appapi.repository.AppRunRepository;

@Service
public class ReportService {

    private final AppRunRepository runRepository;
    private final ObjectMapper objectMapper;

    public ReportService(AppRunRepository runRepository, ObjectMapper objectMapper) {
        this.runRepository = runRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse summary(String sessionId) {
        List<AppRunEntity> runs = isBlank(sessionId)
                ? runRepository.findAllByOrderByCreatedAtDesc()
                : runRepository.findAllBySessionIdOrderByCreatedAtDesc(sessionId);
        ReportSummaryResponse response = new ReportSummaryResponse();
        response.sessionId = sessionId;
        response.totalRuns = runs.size();
        for (AppRunEntity run : runs) {
            if (response.lastRunAt == null || run.getCreatedAt().isAfter(response.lastRunAt)) {
                response.lastRunAt = run.getCreatedAt();
            }
            JsonNode request = readTree(run.getRequestJson());
            JsonNode output = readTree(run.getResponseJson());
            collectPlayers(request, response);
            collectPlayers(output, response);
            if (run.getRunType() == AppRunType.ADVICE) {
                response.adviceRuns++;
                String action = output.path("recommendation").path("action").asText(null);
                if (action != null) {
                    response.recommendations.merge(action, 1L, Long::sum);
                }
            } else if (run.getRunType() == AppRunType.PROFILE) {
                response.profileRuns++;
            } else if (run.getRunType() == AppRunType.ALERT) {
                response.alertRuns++;
                collectAlerts(output, response);
            }
        }
        return response;
    }

    private void collectAlerts(JsonNode output, ReportSummaryResponse response) {
        countAlert(output, response, "tiltAlerts", "TILT_ALERT");
        countAlert(output, response, "heaterAlerts", "HEATER_ALERT");
        countAlert(output, response, "coolerAlerts", "COOLER_ALERT");
        countAlert(output, response, "suspiciousBehaviorAlerts", "SUSPICIOUS_BEHAVIOR");
        countAlert(output, response, "opponentStyleShifts", "OPPONENT_STYLE_SHIFT");
        countAlert(output, response, "bluffFrequencyAnomalies", "BLUFF_FREQUENCY_ANOMALY");
    }

    private void countAlert(JsonNode output, ReportSummaryResponse response, String field, String label) {
        JsonNode values = output.path(field);
        if (values.isArray() && !values.isEmpty()) {
            response.alerts.merge(label, (long) values.size(), Long::sum);
        }
    }

    private void collectPlayers(JsonNode node, ReportSummaryResponse response) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return;
        }
        if (node.isObject()) {
            addText(node.get("player"), response);
            addText(node.get("hero"), response);
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if ("playerStats".equals(field.getKey()) && field.getValue().isObject()) {
                    field.getValue().fieldNames().forEachRemaining(name -> {
                        int dot = name.indexOf('.');
                        if (dot > 0) {
                            response.players.add(name.substring(0, dot));
                        }
                    });
                }
                collectPlayers(field.getValue(), response);
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                collectPlayers(child, response);
            }
        }
    }

    private void addText(JsonNode node, ReportSummaryResponse response) {
        if (node != null && node.isTextual() && !node.asText().isBlank()) {
            response.players.add(node.asText());
        }
    }

    private JsonNode readTree(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Neuspesno citanje sacuvanog JSON-a", ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
