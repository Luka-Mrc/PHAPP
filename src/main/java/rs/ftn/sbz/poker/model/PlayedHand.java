package rs.ftn.sbz.poker.model;

/**
 * Sazeta istorijska informacija o jednoj odigranoj ruci nekog igraca.
 * Koristi se u accumulate pravilima za racunanje VPIP, PFR, 3-bet%,
 * fold-to-3-bet, c-bet% i WTSD%.
 */
public class PlayedHand {

    private String player;
    /** Igrac je dobrovoljno stavio novac u pot (VPIP). */
    private boolean voluntaryPutIn;
    /** Igrac je raise-ovao pre flopa (PFR). */
    private boolean preflopRaise;
    /** Igrac je 3-bet-ovao pre flopa (3-bet%). */
    private boolean threeBet;
    /** Igrac se suocio sa 3-bet-om pre flopa. */
    private boolean facedThreeBet;
    /** Igrac je fold-ovao na 3-bet. */
    private boolean foldedToThreeBet;
    /** Igrac je imao priliku za continuation bet na flopu. */
    private boolean continuationBetOpportunity;
    /** Igrac je napravio continuation bet na flopu. */
    private boolean continuationBet;
    /** Ruka je dosla do showdown-a. */
    private boolean wentToShowdown;

    public PlayedHand() {
    }

    public PlayedHand(String player, boolean voluntaryPutIn, boolean preflopRaise, boolean threeBet) {
        this.player = player;
        this.voluntaryPutIn = voluntaryPutIn;
        this.preflopRaise = preflopRaise;
        this.threeBet = threeBet;
    }

    public PlayedHand(String player, boolean voluntaryPutIn, boolean preflopRaise, boolean threeBet,
                      boolean facedThreeBet, boolean foldedToThreeBet,
                      boolean continuationBetOpportunity, boolean continuationBet,
                      boolean wentToShowdown) {
        this(player, voluntaryPutIn, preflopRaise, threeBet);
        this.facedThreeBet = facedThreeBet;
        this.foldedToThreeBet = foldedToThreeBet;
        this.continuationBetOpportunity = continuationBetOpportunity;
        this.continuationBet = continuationBet;
        this.wentToShowdown = wentToShowdown;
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

    public boolean isFacedThreeBet() {
        return facedThreeBet;
    }

    public void setFacedThreeBet(boolean facedThreeBet) {
        this.facedThreeBet = facedThreeBet;
    }

    public boolean isFoldedToThreeBet() {
        return foldedToThreeBet;
    }

    public void setFoldedToThreeBet(boolean foldedToThreeBet) {
        this.foldedToThreeBet = foldedToThreeBet;
    }

    public boolean isContinuationBetOpportunity() {
        return continuationBetOpportunity;
    }

    public void setContinuationBetOpportunity(boolean continuationBetOpportunity) {
        this.continuationBetOpportunity = continuationBetOpportunity;
    }

    public boolean isContinuationBet() {
        return continuationBet;
    }

    public void setContinuationBet(boolean continuationBet) {
        this.continuationBet = continuationBet;
    }

    public boolean isWentToShowdown() {
        return wentToShowdown;
    }

    public void setWentToShowdown(boolean wentToShowdown) {
        this.wentToShowdown = wentToShowdown;
    }
}
