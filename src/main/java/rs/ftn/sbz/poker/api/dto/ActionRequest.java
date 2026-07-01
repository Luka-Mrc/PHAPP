package rs.ftn.sbz.poker.api.dto;

import rs.ftn.sbz.poker.model.ActionType;
import rs.ftn.sbz.poker.model.Street;

public class ActionRequest {
    public String player;
    public ActionType type;
    public double size;
    public Street street;
    public boolean voluntary = true;
    public double potBefore;
}
