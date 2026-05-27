package rs.ftn.sbz.poker.model;

/** Velicina stack-a nekog igraca. */
public class Stack {

    private String player;
    private double size;

    public Stack() {
    }

    public Stack(String player, double size) {
        this.player = player;
        this.size = size;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return "Stack{" + player + "=" + size + "}";
    }
}
