package pl.geesio.feheaters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.multiblock.IMasterLogic;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryComponentBlockEntity;

/** Część pieca lub odlewni, która podaje energię jako paliwo */
public class ElectricHeaterBlockEntity extends SmelteryComponentBlockEntity {
    private static final String TAG_ENERGY = "energy";
    /** Co ile ticków wysyłać stan energii do graczy */
    private static final int SYNC_INTERVAL = 10;
    /** Ile ticków grzejnik świeci po pobraniu energii; dłużej niż przerwa między pobraniami */
    private static final int LIT_TIME = 60;

    private final HeaterEnergy energy = new HeaterEnergy() {
        @Override
        protected int capacity() {
            return HeaterConfig.CAPACITY.get();
        }

        @Override
        protected int maxInput() {
            return HeaterConfig.MAX_INPUT.get();
        }

        @Override
        protected void onChanged() {
            needsSync = true;
            setChangedFast();
        }
    };
    private final HeaterFuel fuel = new HeaterFuel(energy, FeHeaters.ENERGY, () -> litTime = LIT_TIME);

    private boolean needsSync;
    private int litTime;

    public ElectricHeaterBlockEntity(BlockPos pos, BlockState state) {
        super(FeHeaters.HEATER_ENTITY.get(), pos, state);
    }

    public HeaterEnergy getEnergy() {
        return energy;
    }

    public HeaterFuel getFuel() {
        return fuel;
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, ElectricHeaterBlockEntity heater) {
        boolean lit = heater.litTime > 0;
        if (lit) {
            heater.litTime--;
        }
        if (state.getValue(ElectricHeaterBlock.LIT) != lit) {
            state = state.setValue(ElectricHeaterBlock.LIT, lit);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
        if (heater.needsSync && (level.getGameTime() + pos.hashCode()) % SYNC_INTERVAL == 0) {
            heater.needsSync = false;
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        // tak jak zbiorniki Tinkers': piec wczytany wcześniej dowiaduje się, że grzejnik już jest
        if (level != null && !level.isClientSide) {
            BlockPos master = getMasterPos();
            if (master != null && level.getBlockEntity(master) instanceof IMasterLogic logic) {
                logic.onServantLoad(this);
            }
        }
    }

    @Override
    protected boolean shouldSyncOnUpdate() {
        return true;
    }

    @Override
    protected void saveSynced(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveSynced(tag, registries);
        tag.putInt(TAG_ENERGY, energy.getEnergyStored());
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.load(tag.getInt(TAG_ENERGY));
    }
}
