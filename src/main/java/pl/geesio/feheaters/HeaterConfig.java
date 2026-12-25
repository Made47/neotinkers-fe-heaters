package pl.geesio.feheaters;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Ustawienia serwera, wysyłane też do graczy. Pobór i temperatura są w recepturze, nie tutaj. */
public final class HeaterConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue CAPACITY = BUILDER
        .comment("FE one heater stores. Must be at least the amount in the recipe feheaters:fuel/energy")
        .defineInRange("capacity", 100_000, 1_000, 100_000_000);
    public static final ModConfigSpec.IntValue MAX_INPUT = BUILDER
        .comment("The most FE one heater takes per insert")
        .defineInRange("maxInput", 10_000, 1, 100_000_000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HeaterConfig() {}
}
