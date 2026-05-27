package rs.ftn.sbz.poker.model;

/** Izracunata jacina ruke nekog igraca (nivo 1 forward chaining-a). */
public class HandStrength {

    private String player;
    private HandCategory category;

    public HandStrength() {
    }

    public HandStrength(String player, HandCategory category) {
        this.player = player;
        this.category = category;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public HandCategory getCategory() {
        return category;
    }

    public void setCategory(HandCategory category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "HandStrength{" + player + " " + category + "}";
    }
}
