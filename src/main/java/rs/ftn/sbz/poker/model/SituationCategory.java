package rs.ftn.sbz.poker.model;

/** Kategorija situacije za igraca (nivo 2 forward chaining-a). */
public class SituationCategory {

    private String player;
    private SpotType type;

    public SituationCategory() {
    }

    public SituationCategory(String player, SpotType type) {
        this.player = player;
        this.type = type;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public SpotType getType() {
        return type;
    }

    public void setType(SpotType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "SituationCategory{" + player + " " + type + "}";
    }
}
