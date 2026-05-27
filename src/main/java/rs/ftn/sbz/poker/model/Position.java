package rs.ftn.sbz.poker.model;

/** Pozicija igraca u trenutnoj ruci. */
public class Position {

    private String player;
    private PositionType type;

    public Position() {
    }

    public Position(String player, PositionType type) {
        this.player = player;
        this.type = type;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public PositionType getType() {
        return type;
    }

    public void setType(PositionType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Position{" + player + "=" + type + "}";
    }
}
