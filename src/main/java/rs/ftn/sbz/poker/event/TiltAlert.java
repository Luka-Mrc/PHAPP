package rs.ftn.sbz.poker.event;

/** Upozorenje na tilt korisnika. */
public class TiltAlert {

    private String player;
    private String message;

    public TiltAlert() {
    }

    public TiltAlert(String player, String message) {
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
        return "TILT_ALERT{" + player + ": " + message + "}";
    }
}
