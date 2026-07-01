package rs.ftn.sbz.poker.api.dto;

import java.util.ArrayList;
import java.util.List;

public class ProfileRequest {
    public String player;
    public List<PlayedHandRequest> playedHands = new ArrayList<>();
    public List<ActionRequest> actions = new ArrayList<>();
    public List<PlayerStatRequest> playerStats = new ArrayList<>();
}
