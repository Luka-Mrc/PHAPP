package rs.ftn.sbz.poker.appapi.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;

import rs.ftn.sbz.poker.appapi.model.AppRunType;

public class AppRunResponse {
    public String id;
    public String sessionId;
    public AppRunType type;
    public String label;
    public Instant createdAt;
    public JsonNode request;
    public JsonNode response;
    public List<AppliedTemplateResponse> appliedTemplates = new ArrayList<>();
}
