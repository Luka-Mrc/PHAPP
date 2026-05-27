package rs.ftn.sbz.poker.event;

/** Dogadjaj: igrac je dobio pot date velicine. CEP event. */
public class PotWon {

    private String player;
    private double amount;
    private long ts;

    public PotWon() {
    }

    public PotWon(String player, double amount, long ts) {
        this.player = player;
        this.amount = amount;
        this.ts = ts;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getTs() {
        return ts;
    }

    public void setTs(long ts) {
        this.ts = ts;
    }

    @Override
    public String toString() {
        return "PotWon{" + player + " " + amount + " @" + ts + "}";
    }
}
