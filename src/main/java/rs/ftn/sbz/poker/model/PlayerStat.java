package rs.ftn.sbz.poker.model;

/**
 * Jedna izracunata statistika protivnika, npr. ("Petar", "VPIP", 17.0).
 * Naziv statistike: VPIP, PFR, AF, THREE_BET, FOLD_TO_THREE_BET,
 * C_BET, WTSD, AVG_RAISE_RATIO, HANDS.
 */
public class PlayerStat {

    private String player;
    private String name;
    private double value;

    public PlayerStat() {
    }

    public PlayerStat(String player, String name, double value) {
        this.player = player;
        this.name = name;
        this.value = value;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "PlayerStat{" + player + " " + name + "=" + value + "}";
    }
}
