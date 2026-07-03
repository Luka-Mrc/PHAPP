package rs.ftn.sbz.poker.appapi.dto;

import rs.ftn.sbz.poker.appapi.model.StrategyTemplateType;

public class StrategyTemplateRequest {
    public String name;
    public StrategyTemplateType type;
    public Boolean enabled;
    public Double value;
    public Integer priority;
    public String description;
}
