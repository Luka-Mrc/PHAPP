package rs.ftn.sbz.poker.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ftn.sbz.poker.api.dto.AdviceRequest;
import rs.ftn.sbz.poker.api.dto.AdviceResponse;
import rs.ftn.sbz.poker.api.dto.AlertRequest;
import rs.ftn.sbz.poker.api.dto.AlertResponse;
import rs.ftn.sbz.poker.api.dto.ProfileRequest;
import rs.ftn.sbz.poker.api.dto.ProfileResponse;

@RestController
@RequestMapping("/api/advisor")
public class PokerAdvisorController {

    private final PokerAdvisorService service;

    public PokerAdvisorController(PokerAdvisorService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/recommendation")
    public AdviceResponse recommendation(@RequestBody AdviceRequest request) {
        return service.recommend(request);
    }

    @PostMapping("/profile")
    public ProfileResponse profile(@RequestBody ProfileRequest request) {
        return service.profile(request);
    }

    @PostMapping("/alerts")
    public AlertResponse alerts(@RequestBody AlertRequest request) {
        return service.alerts(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
