package rs.ftn.sbz.poker.model;

/** Klasifikovani profil protivnika (rezultat backward chaining-a). */
public class OpponentProfile {

    private String player;
    private ProfileType type;
    private Confidence confidence;

    public OpponentProfile() {
    }

    public OpponentProfile(String player, ProfileType type, Confidence confidence) {
        this.player = player;
        this.type = type;
        this.confidence = confidence;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public ProfileType getType() {
        return type;
    }

    public void setType(ProfileType type) {
        this.type = type;
    }

    public Confidence getConfidence() {
        return confidence;
    }

    public void setConfidence(Confidence confidence) {
        this.confidence = confidence;
    }

    @Override
    public String toString() {
        return "OpponentProfile{" + player + " " + type + " (" + confidence + ")}";
    }
}
