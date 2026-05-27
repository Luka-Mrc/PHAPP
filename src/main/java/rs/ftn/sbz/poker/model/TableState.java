package rs.ftn.sbz.poker.model;

/** Stanje stola - broj aktivnih igraca u ruci. */
public class TableState {

    private int activePlayers;

    public TableState() {
    }

    public TableState(int activePlayers) {
        this.activePlayers = activePlayers;
    }

    public int getActivePlayers() {
        return activePlayers;
    }

    public void setActivePlayers(int activePlayers) {
        this.activePlayers = activePlayers;
    }
}
