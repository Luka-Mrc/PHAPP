package rs.ftn.sbz.poker.model;

/** Finalna preporuka akcije (nivo 3 forward chaining-a). */
public class Recommendation {

    private String player;
    private ActionType action;
    private double size;
    private String explanation;

    public Recommendation() {
    }

    public Recommendation(String player, ActionType action, double size, String explanation) {
        this.player = player;
        this.action = action;
        this.size = size;
        this.explanation = explanation;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    @Override
    public String toString() {
        return "PREPORUKA: " + action + (size > 0 ? " " + Math.round(size) : "")
                + "\nOBRAZLOZENJE: " + explanation;
    }
}
