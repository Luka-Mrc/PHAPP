package rs.ftn.sbz.poker.api.dto;

import java.util.ArrayList;
import java.util.List;

public class AlertRequest {
    public List<PotEventRequest> wins = new ArrayList<>();
    public List<PotEventRequest> losses = new ArrayList<>();
    public List<PlayerActionEventRequest> actions = new ArrayList<>();
    public List<ShowdownEventRequest> showdowns = new ArrayList<>();
    public List<PlayerStatRequest> playerStats = new ArrayList<>();
}
