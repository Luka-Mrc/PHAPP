package rs.ftn.sbz.poker.model;

/** SPR = stack / pot za datog igraca. */
public class StackToPotRatio {

    private String player;
    private double spr;

    public StackToPotRatio() {
    }

    public StackToPotRatio(String player, double spr) {
        this.player = player;
        this.spr = spr;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public double getSpr() {
        return spr;
    }

    public void setSpr(double spr) {
        this.spr = spr;
    }

    @Override
    public String toString() {
        return "SPR{" + player + "=" + String.format("%.2f", spr) + "}";
    }
}
