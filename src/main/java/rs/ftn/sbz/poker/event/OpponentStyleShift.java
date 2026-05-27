package rs.ftn.sbz.poker.event;

/** Upozorenje: protivnik je znacajno promenio stil igre. */
public class OpponentStyleShift {

    private String player;
    private String message;

    public OpponentStyleShift() {
    }

    public OpponentStyleShift(String player, String message) {
        this.player = player;
        this.message = message;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "OPPONENT_STYLE_SHIFT{" + player + ": " + message + "}";
    }
}
