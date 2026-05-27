package rs.ftn.sbz.poker.event;

/** Upozorenje: serija velikih gubitaka (cooler). */
public class CoolerAlert {

    private String player;
    private String message;

    public CoolerAlert() {
    }

    public CoolerAlert(String player, String message) {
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
        return "COOLER_ALERT{" + player + ": " + message + "}";
    }
}
