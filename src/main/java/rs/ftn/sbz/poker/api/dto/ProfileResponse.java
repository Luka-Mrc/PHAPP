package rs.ftn.sbz.poker.api.dto;

import java.util.Map;

import rs.ftn.sbz.poker.model.OpponentProfile;

public class ProfileResponse {
    public OpponentProfile profile;
    public Map<String, Double> playerStats;
}
