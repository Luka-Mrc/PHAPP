package rs.ftn.sbz.poker.model;

/** Detektovani draw za nekog igraca. */
public class Draw {

    private String player;
    private DrawType type;

    public Draw() {
    }

    public Draw(String player, DrawType type) {
        this.player = player;
        this.type = type;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public DrawType getType() {
        return type;
    }

    public void setType(DrawType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "Draw{" + player + " " + type + "}";
    }
}
