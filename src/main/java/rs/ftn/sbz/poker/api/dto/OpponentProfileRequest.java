package rs.ftn.sbz.poker.api.dto;

import rs.ftn.sbz.poker.model.Confidence;
import rs.ftn.sbz.poker.model.ProfileType;

public class OpponentProfileRequest {
    public String player;
    public ProfileType type;
    public Confidence confidence = Confidence.LOW;
}
