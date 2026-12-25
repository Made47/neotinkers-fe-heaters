package pl.geesio.feheaters;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.tconstruct.smeltery.block.component.SearedBlock;

@Mod(FeHeaters.MOD_ID)
public class FeHeaters {
    public static final String MOD_ID = "feheaters";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, MOD_ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, MOD_ID);

    /** Do pieca (smeltery) i pod mały piec (melter) */
    public static final DeferredBlock<ElectricHeaterBlock> SEARED_HEATER = BLOCKS.register("seared_electric_heater",
        () -> new ElectricHeaterBlock(properties(MapColor.COLOR_GRAY, SoundType.METAL).strength(6, 18)));
    /** Do odlewni (foundry) i pod stopownicę (alloyer) */
    public static final DeferredBlock<ElectricHeaterBlock> SCORCHED_HEATER = BLOCKS.register("scorched_electric_heater",
        () -> new ElectricHeaterBlock(properties(MapColor.TERRACOTTA_BROWN, SoundType.BASALT).strength(7.5F, 24)));

    public static final DeferredItem<BlockItem> SEARED_HEATER_ITEM = ITEMS.registerSimpleBlockItem(SEARED_HEATER);
    public static final DeferredItem<BlockItem> SCORCHED_HEATER_ITEM = ITEMS.registerSimpleBlockItem(SCORCHED_HEATER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricHeaterBlockEntity>> HEATER_ENTITY = BLOCK_ENTITIES.register("electric_heater",
        () -> BlockEntityType.Builder.of(ElectricHeaterBlockEntity::new, SEARED_HEATER.get(), SCORCHED_HEATER.get()).build(null));

    /**
     * Energia widziana przez Tinkers' jako płyn paliwa: 1 mB = 1 FE. Dzięki temu temperaturę, szybkość i pobór
     * ustala zwykła receptura tconstruct:melting_fuel. Płyn nie ma wiadra ani bloku i nie wychodzi z grzejnika.
     */
    public static final DeferredHolder<FluidType, FluidType> ENERGY_TYPE = FLUID_TYPES.register("energy",
        () -> new FluidType(FluidType.Properties.create().temperature(1800).lightLevel(8)));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> ENERGY = FLUIDS.register("energy", () -> new BaseFlowingFluid.Source(fluidProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_ENERGY = FLUIDS.register("flowing_energy", () -> new BaseFlowingFluid.Flowing(fluidProperties()));

    private static final ResourceKey<CreativeModeTab> SMELTERY_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("tconstruct", "smeltery"));

    public FeHeaters(IEventBus bus, ModContainer container) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        bus.addListener(FeHeaters::registerCapabilities);
        bus.addListener(FeHeaters::addToTab);
        container.registerConfig(ModConfig.Type.SERVER, HeaterConfig.SPEC);
    }

    private static BaseFlowingFluid.Properties fluidProperties() {
        return new BaseFlowingFluid.Properties(ENERGY_TYPE, ENERGY, FLOWING_ENERGY);
    }

    private static Properties properties(MapColor color, SoundType sound) {
        return Properties.of().mapColor(color).sound(sound).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
            .isValidSpawn(SearedBlock.VALID_SPAWN)
            .lightLevel(state -> state.getValue(ElectricHeaterBlock.LIT) ? 10 : 0);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HEATER_ENTITY.get(), (heater, side) -> heater.getEnergy());
        // Tinkers' pyta o paliwo bez podania strony; rury podają stronę, więc nie wypompują energii jako płynu
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEATER_ENTITY.get(), (heater, side) -> side == null ? heater.getFuel() : null);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(SMELTERY_TAB)) {
            event.accept(SEARED_HEATER_ITEM);
            event.accept(SCORCHED_HEATER_ITEM);
        }
    }
}
