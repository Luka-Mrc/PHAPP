package rs.ftn.sbz.poker.event;

/** Dogadjaj: showdown u kome je igrac pokazao karte (i da li je blefirao). CEP event. */
public class ShowdownEvent {

    private String player;
    private boolean bluff;
    private long ts;

    public ShowdownEvent() {
    }

    public ShowdownEvent(String player, boolean bluff, long ts) {
        this.player = player;
        this.bluff = bluff;
        this.ts = ts;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public boolean isBluff() {
        return bluff;
    }

    public void setBluff(boolean bluff) {
        this.bluff = bluff;
    }

    public long getTs() {
        return ts;
    }

    public void setTs(long ts) {
        this.ts = ts;
    }
}
