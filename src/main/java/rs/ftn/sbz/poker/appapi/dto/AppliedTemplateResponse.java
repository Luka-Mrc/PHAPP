package rs.ftn.sbz.poker.appapi.dto;

import rs.ftn.sbz.poker.appapi.model.StrategyTemplateType;

public class AppliedTemplateResponse {
    public String id;
    public String name;
    public StrategyTemplateType type;
    public double value;
    public String effect;

    public AppliedTemplateResponse() {
    }

    public AppliedTemplateResponse(String id, String name, StrategyTemplateType type, double value, String effect) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.value = value;
        this.effect = effect;
    }
}
