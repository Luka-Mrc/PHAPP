package rs.ftn.sbz.poker.event;

/** Upozorenje: serija velikih dobitaka (heater). */
public class HeaterAlert {

    private String player;
    private String message;

    public HeaterAlert() {
    }

    public HeaterAlert(String player, String message) {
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
        return "HEATER_ALERT{" + player + ": " + message + "}";
    }
}
