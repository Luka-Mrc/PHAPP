package rs.ftn.sbz.poker.model;

/** Trenutna velicina pot-a. */
public class Pot {

    private double size;

    public Pot() {
    }

    public Pot(double size) {
        this.size = size;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return "Pot{" + size + "}";
    }
}
