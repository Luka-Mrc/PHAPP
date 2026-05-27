package rs.ftn.sbz.poker.model;

/**
 * Opseg dozvoljenih vrednosti jedne statistike za jedan profil,
 * npr. ("TAG", "VPIP", 15, 22). Koristi se u backward chaining upitima.
 */
public class ProfileRange {

    private String profile;
    private String stat;
    private double min;
    private double max;

    public ProfileRange() {
    }

    public ProfileRange(String profile, String stat, double min, double max) {
        this.profile = profile;
        this.stat = stat;
        this.min = min;
        this.max = max;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getStat() {
        return stat;
    }

    public void setStat(String stat) {
        this.stat = stat;
    }

    public double getMin() {
        return min;
    }

    public void setMin(double min) {
        this.min = min;
    }

    public double getMax() {
        return max;
    }

    public void setMax(double max) {
        this.max = max;
    }
}
