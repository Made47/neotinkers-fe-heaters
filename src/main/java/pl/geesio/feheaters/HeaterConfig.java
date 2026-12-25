package pl.geesio.feheaters;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Ustawienia serwera, wysyłane też do graczy. */
public final class HeaterConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue CAPACITY = BUILDER
        .comment("FE one heater stores")
        .defineInRange("capacity", 100_000, 1, 100_000_000);
    public static final ModConfigSpec.IntValue MAX_INPUT = BUILDER
        .comment("The most FE one heater takes per insert")
        .defineInRange("maxInput", 10_000, 1, 100_000_000);

    public static final ModConfigSpec.IntValue ENERGY_PER_TICK = BUILDER
        .comment("FE/t a melter or alloyer uses while it works. Smelteries and foundries use a multiple of it, growing with their size like for other fuels")
        .defineInRange("energyPerTick", 50, 1, 100_000);
    public static final ModConfigSpec.IntValue TEMPERATURE = BUILDER
        .comment("The highest melting temperature in °C. Lava is 1000, blazing blood is 1500")
        .defineInRange("temperature", 1500, 1, 100_000);
    public static final ModConfigSpec.IntValue SPEED = BUILDER
        .comment("Melting speed. Lava is 10, blazing blood is 15")
        .defineInRange("speed", 15, 1, 10_000);

    /** Piec zużywa ciepło raz na 4 ticki */
    public static int unitCost() {
        return ENERGY_PER_TICK.get() * 4;
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HeaterConfig() {}
}
