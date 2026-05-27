package rs.ftn.sbz.poker.model;

/** Minimalni equity (0..1) potreban da bi call bio isplativ. */
public class PotOdds {

    private double requiredEquity;

    public PotOdds() {
    }

    public PotOdds(double requiredEquity) {
        this.requiredEquity = requiredEquity;
    }

    public double getRequiredEquity() {
        return requiredEquity;
    }

    public void setRequiredEquity(double requiredEquity) {
        this.requiredEquity = requiredEquity;
    }

    /** Pomocno: kao procenat. */
    public double getRequiredEquityPercent() {
        return requiredEquity * 100.0;
    }

    @Override
    public String toString() {
        return "PotOdds{required=" + String.format("%.1f%%", requiredEquity * 100) + "}";
    }
}
