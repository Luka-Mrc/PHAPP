package rs.ftn.sbz.poker.event;

/** Upozorenje na sumnjivo (bot-like) ponasanje protivnika. */
public class SuspiciousBehaviorAlert {

    private String player;
    private String message;

    public SuspiciousBehaviorAlert() {
    }

    public SuspiciousBehaviorAlert(String player, String message) {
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
        return "SUSPICIOUS_BEHAVIOR{" + player + ": " + message + "}";
    }
}
