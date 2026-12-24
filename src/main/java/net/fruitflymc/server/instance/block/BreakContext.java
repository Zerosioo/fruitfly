package net.fruitflymc.server.instance.block;

/**
 * Environmental and status-effect context affecting block breaking duration,
 *.
 */
public record BreakContext(
        int hasteLevel,
        int conduitPowerLevel,
        int miningFatigueLevel,
        boolean underwater,
        boolean aquaAffinity,
        boolean flying,
        boolean airborne
) {
    public static final BreakContext DEFAULT = new BreakContext(0, 0, 0, false, false, false, false);

    public static @org.jetbrains.annotations.NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private int hasteLevel;
        private int conduitPowerLevel;
        private int miningFatigueLevel;
        private boolean underwater;
        private boolean aquaAffinity;
        private boolean flying;
        private boolean airborne;

        public Builder hasteLevel(int v) { this.hasteLevel = v; return this; }
        public Builder conduitPowerLevel(int v) { this.conduitPowerLevel = v; return this; }
        public Builder miningFatigueLevel(int v) { this.miningFatigueLevel = v; return this; }
        public Builder underwater(boolean v) { this.underwater = v; return this; }
        public Builder aquaAffinity(boolean v) { this.aquaAffinity = v; return this; }
        public Builder flying(boolean v) { this.flying = v; return this; }
        public Builder airborne(boolean v) { this.airborne = v; return this; }
        public BreakContext build() {
            return new BreakContext(hasteLevel, conduitPowerLevel, miningFatigueLevel, underwater, aquaAffinity, flying, airborne);
        }
    }
}
