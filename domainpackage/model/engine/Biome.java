package domainpackage.model.engine;

public enum Biome {
    OCEAN(false, 0.0f, 0x2E86C1),
    BEACH(true,  1.5f, 0xF4D03F),
    PLAINS(true, 1.0f, 0x58D68D),
    FOREST(true, 2.0f, 0x196F3D);

    private final boolean buildable;
    private final float buildCostMultiplier;
    private final int debugColorHex;

    Biome(boolean buildable, float buildCostMultiplier, int debugColorHex) {
        this.buildable = buildable;
        this.buildCostMultiplier = buildCostMultiplier;
        this.debugColorHex = debugColorHex;
    }

    public boolean isBuildable() { return buildable; }
    public float getBuildCostMultiplier() { return buildCostMultiplier; }
    public int getDebugColorHex() { return debugColorHex; }

    public static Biome fromHeight(float height) {
        if (height < 0.41f) return OCEAN;
        if (height < 0.44f) return BEACH;
        if (height < 0.60f) return PLAINS;
        return FOREST;
    }
}