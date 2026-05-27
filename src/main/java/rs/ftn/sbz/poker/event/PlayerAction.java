package rs.ftn.sbz.poker.event;

import rs.ftn.sbz.poker.model.ActionType;

/** Dogadjaj: akcija igraca u realnom vremenu. CEP event. */
public class PlayerAction {

    private String player;
    private ActionType type;
    private double size;
    /** Da li akcija odstupa od uobicajenog stila igraca (za tilt detekciju). */
    private boolean atypicalForPlayer;
    /** Vreme razmisljanja pre odluke u milisekundama (za bot detekciju). */
    private long decisionMillis;
    private long ts;

    public PlayerAction() {
    }

    public PlayerAction(String player, ActionType type, double size,
                        boolean atypicalForPlayer, long decisionMillis, long ts) {
        this.player = player;
        this.type = type;
        this.size = size;
        this.atypicalForPlayer = atypicalForPlayer;
        this.decisionMillis = decisionMillis;
        this.ts = ts;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public ActionType getType() {
        return type;
    }

    public void setType(ActionType type) {
        this.type = type;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public boolean isAtypicalForPlayer() {
        return atypicalForPlayer;
    }

    public void setAtypicalForPlayer(boolean atypicalForPlayer) {
        this.atypicalForPlayer = atypicalForPlayer;
    }

    public long getDecisionMillis() {
        return decisionMillis;
    }

    public void setDecisionMillis(long decisionMillis) {
        this.decisionMillis = decisionMillis;
    }

    public long getTs() {
        return ts;
    }

    public void setTs(long ts) {
        this.ts = ts;
    }
}
