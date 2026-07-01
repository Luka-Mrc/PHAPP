package rs.ftn.sbz.poker.api.dto;

import java.util.List;
import java.util.Map;

import rs.ftn.sbz.poker.model.BoardTexture;
import rs.ftn.sbz.poker.model.Draw;
import rs.ftn.sbz.poker.model.HandStrength;
import rs.ftn.sbz.poker.model.OpponentProfile;
import rs.ftn.sbz.poker.model.PotOdds;
import rs.ftn.sbz.poker.model.Recommendation;
import rs.ftn.sbz.poker.model.SituationCategory;
import rs.ftn.sbz.poker.model.StackToPotRatio;

public class AdviceResponse {
    public Recommendation recommendation;
    public HandStrength handStrength;
    public List<Draw> draws;
    public BoardTexture boardTexture;
    public PotOdds potOdds;
    public StackToPotRatio stackToPotRatio;
    public SituationCategory situation;
    public List<OpponentProfile> opponentProfiles;
    public Map<String, Double> playerStats;
}
