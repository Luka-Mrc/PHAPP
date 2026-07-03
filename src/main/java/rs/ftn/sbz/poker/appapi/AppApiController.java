package rs.ftn.sbz.poker.appapi;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rs.ftn.sbz.poker.appapi.dto.AdviceRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AlertRunRequest;
import rs.ftn.sbz.poker.appapi.dto.AppRunResponse;
import rs.ftn.sbz.poker.appapi.dto.ProfileRunRequest;
import rs.ftn.sbz.poker.appapi.dto.ReportSummaryResponse;
import rs.ftn.sbz.poker.appapi.dto.SessionRequest;
import rs.ftn.sbz.poker.appapi.dto.SessionResponse;
import rs.ftn.sbz.poker.appapi.dto.StrategyTemplateRequest;
import rs.ftn.sbz.poker.appapi.dto.StrategyTemplateResponse;
import rs.ftn.sbz.poker.appapi.model.AppRunType;
import rs.ftn.sbz.poker.appapi.service.AppWorkflowService;
import rs.ftn.sbz.poker.appapi.service.ReportService;
import rs.ftn.sbz.poker.appapi.service.SessionService;
import rs.ftn.sbz.poker.appapi.service.StrategyTemplateService;

@RestController
@RequestMapping("/api/app")
public class AppApiController {

    private final SessionService sessionService;
    private final AppWorkflowService workflowService;
    private final StrategyTemplateService templateService;
    private final ReportService reportService;

    public AppApiController(SessionService sessionService,
                            AppWorkflowService workflowService,
                            StrategyTemplateService templateService,
                            ReportService reportService) {
        this.sessionService = sessionService;
        this.workflowService = workflowService;
        this.templateService = templateService;
        this.reportService = reportService;
    }

    @GetMapping("/sessions")
    public List<SessionResponse> sessions() {
        return sessionService.list();
    }

    @PostMapping("/sessions")
    public SessionResponse createSession(@RequestBody SessionRequest request) {
        return sessionService.create(request);
    }

    @PatchMapping("/sessions/{id}")
    public SessionResponse updateSession(@PathVariable("id") String id, @RequestBody SessionRequest request) {
        return sessionService.update(id, request);
    }

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable("id") String id) {
        sessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/runs/advice")
    public AppRunResponse runAdvice(@RequestBody AdviceRunRequest request) {
        return workflowService.executeAdvice(request);
    }

    @PostMapping("/runs/profile")
    public AppRunResponse runProfile(@RequestBody ProfileRunRequest request) {
        return workflowService.executeProfile(request);
    }

    @PostMapping("/runs/alerts")
    public AppRunResponse runAlerts(@RequestBody AlertRunRequest request) {
        return workflowService.executeAlerts(request);
    }

    @GetMapping("/runs")
    public List<AppRunResponse> runs(@RequestParam(name = "sessionId", required = false) String sessionId,
                                     @RequestParam(name = "type", required = false) AppRunType type,
                                     @RequestParam(name = "limit", defaultValue = "50") int limit) {
        return workflowService.listRuns(sessionId, type, limit);
    }

    @GetMapping("/runs/{id}")
    public AppRunResponse run(@PathVariable("id") String id) {
        return workflowService.getRun(id);
    }

    @DeleteMapping("/runs/{id}")
    public ResponseEntity<Void> deleteRun(@PathVariable("id") String id) {
        workflowService.deleteRun(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/strategy-templates")
    public List<StrategyTemplateResponse> templates() {
        return templateService.list();
    }

    @PostMapping("/strategy-templates")
    public StrategyTemplateResponse createTemplate(@RequestBody StrategyTemplateRequest request) {
        return templateService.create(request);
    }

    @PatchMapping("/strategy-templates/{id}")
    public StrategyTemplateResponse updateTemplate(@PathVariable("id") String id,
                                                   @RequestBody StrategyTemplateRequest request) {
        return templateService.update(id, request);
    }

    @DeleteMapping("/strategy-templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable("id") String id) {
        templateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/summary")
    public ReportSummaryResponse summary(@RequestParam(name = "sessionId", required = false) String sessionId) {
        return reportService.summary(sessionId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
