package rs.ftn.sbz.poker.api.dto;

import rs.ftn.sbz.poker.model.ActionType;

public class PlayerActionEventRequest {
    public String player;
    public ActionType type;
    public double size;
    public boolean atypicalForPlayer;
    public long decisionMillis;
    public long timestamp;
}
