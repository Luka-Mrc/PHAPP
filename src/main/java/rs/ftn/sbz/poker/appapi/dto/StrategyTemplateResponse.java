package rs.ftn.sbz.poker.appapi.dto;

import java.time.Instant;

import rs.ftn.sbz.poker.appapi.model.StrategyTemplateType;

public class StrategyTemplateResponse {
    public String id;
    public String name;
    public StrategyTemplateType type;
    public boolean enabled;
    public double value;
    public int priority;
    public String description;
    public Instant createdAt;
    public Instant updatedAt;
}
