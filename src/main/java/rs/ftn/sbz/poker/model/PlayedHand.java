package rs.ftn.sbz.poker.model;

/**
 * Sazeta istorijska informacija o jednoj odigranoj ruci nekog igraca.
 * Koristi se u accumulate pravilima za racunanje VPIP, PFR i 3-bet%.
 */
public class PlayedHand {

    private String player;
    /** Igrac je dobrovoljno stavio novac u pot (VPIP). */
    private boolean voluntaryPutIn;
    /** Igrac je raise-ovao pre flopa (PFR). */
    private boolean preflopRaise;
    /** Igrac je 3-bet-ovao pre flopa (3-bet%). */
    private boolean threeBet;

    public PlayedHand() {
    }

    public PlayedHand(String player, boolean voluntaryPutIn, boolean preflopRaise, boolean threeBet) {
        this.player = player;
        this.voluntaryPutIn = voluntaryPutIn;
        this.preflopRaise = preflopRaise;
        this.threeBet = threeBet;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public boolean isVoluntaryPutIn() {
        return voluntaryPutIn;
    }

    public void setVoluntaryPutIn(boolean voluntaryPutIn) {
        this.voluntaryPutIn = voluntaryPutIn;
    }

    public boolean isPreflopRaise() {
        return preflopRaise;
    }

    public void setPreflopRaise(boolean preflopRaise) {
        this.preflopRaise = preflopRaise;
    }

    public boolean isThreeBet() {
        return threeBet;
    }

    public void setThreeBet(boolean threeBet) {
        this.threeBet = threeBet;
    }
}
