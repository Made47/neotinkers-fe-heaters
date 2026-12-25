package pl.geesio.feheaters.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.geesio.feheaters.ElectricBurner;
import pl.geesio.feheaters.ElectricFuel;
import pl.geesio.feheaters.HeaterConfig;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.FuelModule;

import java.util.List;

/** Piec bierze FE prosto z grzejników i płaci w chwili zużycia ciepła */
@Mixin(FuelModule.class)
public abstract class FuelModuleMixin implements ElectricFuel {
    @Shadow @Final protected MantleBlockEntity parent;
    @Shadow protected int fuel;
    @Shadow protected int fuelQuality;
    @Shadow protected int temperature;
    @Shadow protected int rate;

    @Unique
    private final ElectricBurner feheaters$burner = new ElectricBurner();

    @Override
    public List<BlockPos> feheaters$positions() {
        return List.of();
    }

    @Override
    public int feheaters$findEnergy(boolean consume) {
        Level level = parent.getLevel();
        if (level == null || level.isClientSide) {
            return 0;
        }
        var heaters = ElectricFuel.heaters(level, feheaters$positions());
        if (heaters.isEmpty() || !feheaters$burner.canHeat(heaters, HeaterConfig.unitCost())) {
            return 0;
        }
        int heat = HeaterConfig.TEMPERATURE.get();
        if (consume) {
            feheaters$burner.start(level.getGameTime());
            fuel = 1;
            fuelQuality = 1;
            temperature = heat;
            rate = HeaterConfig.SPEED.get();
            parent.setChangedFast();
        }
        return heat;
    }

    @Inject(method = "decreaseFuel", at = @At("HEAD"))
    private void feheaters$pay(int amount, CallbackInfo ci) {
        Level level = parent.getLevel();
        if (level != null && !level.isClientSide) {
            feheaters$burner.pay(ElectricFuel.heaters(level, feheaters$positions()), amount, HeaterConfig.unitCost());
        }
    }

    /** Okno pieca dostaje paliwo po zużyciu, czyli 0; płomień ma się palić przez cały czas grzania */
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void feheaters$showFlame(int index, CallbackInfoReturnable<Integer> cir) {
        Level level = parent.getLevel();
        if (index == 0 && fuel == 0 && level != null && !level.isClientSide && feheaters$burner.hasFlame(level.getGameTime())) {
            cir.setReturnValue(1);
        }
    }
}
