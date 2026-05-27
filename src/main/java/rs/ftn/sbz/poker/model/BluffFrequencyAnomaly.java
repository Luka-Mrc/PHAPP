package rs.ftn.sbz.poker.model;

/** Oznaka da protivnik blefira nesrazmerno cesto (omogucava bluff-catch). */
public class BluffFrequencyAnomaly {

    private String player;

    public BluffFrequencyAnomaly() {
    }

    public BluffFrequencyAnomaly(String player) {
        this.player = player;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }
}
