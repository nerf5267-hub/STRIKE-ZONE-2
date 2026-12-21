package dev.swap.utility;

public enum SpeedMode {
    VERY_SLOW("НЕВЪЕБИЧЕСКИ МЕДЛЕННО", 0.08),
    NORMAL("НАВАЛЬНО", 1.0),
    VERY_FAST("НЕВЪЕБИЧЕСКИ БЫСТРО", 3.2);

    public final String label;
    public final double multiplier;

    SpeedMode(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public SpeedMode next() {
        SpeedMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
