package rs.ftn.sbz.poker.api.dto;

public class PlayedHandRequest {
    public String player;
    public boolean voluntaryPutIn;
    public boolean preflopRaise;
    public boolean threeBet;
    public boolean facedThreeBet;
    public boolean foldedToThreeBet;
    public boolean continuationBetOpportunity;
    public boolean continuationBet;
    public boolean wentToShowdown;
}
