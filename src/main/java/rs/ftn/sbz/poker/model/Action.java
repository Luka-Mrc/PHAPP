package rs.ftn.sbz.poker.model;

/** Akcija igraca u nekoj ruci (koristi se i u forward chaining-u i u accumulate-u). */
public class Action {

    private String player;
    private ActionType type;
    private double size;
    /** Velicina pot-a pre ove akcije, koristi se za avg raise ratio. */
    private double potBefore;
    private Street street;
    /** Da li je novac stavljen dobrovoljno (bitno za VPIP). */
    private boolean voluntary;

    public Action() {
    }

    public Action(String player, ActionType type, double size, Street street) {
        this(player, type, size, street, true);
    }

    public Action(String player, ActionType type, double size, Street street, boolean voluntary) {
        this.player = player;
        this.type = type;
        this.size = size;
        this.street = street;
        this.voluntary = voluntary;
    }

    public Action(String player, ActionType type, double size, Street street, boolean voluntary, double potBefore) {
        this(player, type, size, street, voluntary);
        this.potBefore = potBefore;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public ActionType getType() {
        return type;
    }

    public void setType(ActionType type) {
        this.type = type;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public double getPotBefore() {
        return potBefore;
    }

    public void setPotBefore(double potBefore) {
        this.potBefore = potBefore;
    }

    public double getRaiseRatio() {
        if (potBefore <= 0) {
            return 0;
        }
        return size / potBefore;
    }

    public Street getStreet() {
        return street;
    }

    public void setStreet(Street street) {
        this.street = street;
    }

    public boolean isVoluntary() {
        return voluntary;
    }

    public void setVoluntary(boolean voluntary) {
        this.voluntary = voluntary;
    }

    @Override
    public String toString() {
        return "Action{" + player + " " + type + " " + size + " @" + street + "}";
    }
}
