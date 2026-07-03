package rs.ftn.sbz.poker.appapi.dto;

import rs.ftn.sbz.poker.api.dto.AlertRequest;

public class AlertRunRequest {
    public String sessionId;
    public String label;
    public AlertRequest payload;
}
