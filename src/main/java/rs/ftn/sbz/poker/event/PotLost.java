package rs.ftn.sbz.poker.event;

/** Dogadjaj: igrac je izgubio pot date velicine. CEP event. */
public class PotLost {

    private String player;
    private double amount;
    private long ts;

    public PotLost() {
    }

    public PotLost(String player, double amount, long ts) {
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
        return "PotLost{" + player + " " + amount + " @" + ts + "}";
    }
}
