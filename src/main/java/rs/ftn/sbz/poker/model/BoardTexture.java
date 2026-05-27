package rs.ftn.sbz.poker.model;

/** Klasifikacija teksture board-a (nivo 1 forward chaining-a). */
public class BoardTexture {

    private TextureType type;
    private boolean flushDrawPossible;
    private boolean paired;
    private boolean monotone;
    private boolean twoTone;
    private boolean connected;

    public BoardTexture() {
    }

    public BoardTexture(TextureType type, boolean flushDrawPossible, boolean paired,
                        boolean monotone, boolean twoTone, boolean connected) {
        this.type = type;
        this.flushDrawPossible = flushDrawPossible;
        this.paired = paired;
        this.monotone = monotone;
        this.twoTone = twoTone;
        this.connected = connected;
    }

    public TextureType getType() {
        return type;
    }

    public void setType(TextureType type) {
        this.type = type;
    }

    public boolean isFlushDrawPossible() {
        return flushDrawPossible;
    }

    public void setFlushDrawPossible(boolean flushDrawPossible) {
        this.flushDrawPossible = flushDrawPossible;
    }

    public boolean isPaired() {
        return paired;
    }

    public void setPaired(boolean paired) {
        this.paired = paired;
    }

    public boolean isMonotone() {
        return monotone;
    }

    public void setMonotone(boolean monotone) {
        this.monotone = monotone;
    }

    public boolean isTwoTone() {
        return twoTone;
    }

    public void setTwoTone(boolean twoTone) {
        this.twoTone = twoTone;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    @Override
    public String toString() {
        return "BoardTexture{" + type + ", flushDraw=" + flushDrawPossible
                + ", paired=" + paired + ", connected=" + connected + "}";
    }
}
