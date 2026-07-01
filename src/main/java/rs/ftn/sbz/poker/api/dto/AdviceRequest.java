package rs.ftn.sbz.poker.api.dto;

import java.util.ArrayList;
import java.util.List;

import rs.ftn.sbz.poker.model.PositionType;
import rs.ftn.sbz.poker.model.Street;

public class AdviceRequest {
    public String hero = "self";
    public List<String> holeCards = new ArrayList<>();
    public List<String> boardCards = new ArrayList<>();
    public Street street;
    public PositionType position;
    public double pot;
    public double stack;
    public int activePlayers = 2;
    public List<ActionRequest> actions = new ArrayList<>();
    public List<OpponentProfileRequest> opponentProfiles = new ArrayList<>();
    public List<PlayerStatRequest> playerStats = new ArrayList<>();
    public List<PlayedHandRequest> playedHands = new ArrayList<>();
    public List<String> bluffAnomalyPlayers = new ArrayList<>();
}
