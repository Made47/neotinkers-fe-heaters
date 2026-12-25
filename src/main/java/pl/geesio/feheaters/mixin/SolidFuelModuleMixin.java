package pl.geesio.feheaters.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.geesio.feheaters.ElectricFuel;
import slimeknights.tconstruct.smeltery.block.entity.module.SolidFuelModule;

import java.util.List;

/** Melter i alloyer: grzejnik pod spodem */
@Mixin(SolidFuelModule.class)
public abstract class SolidFuelModuleMixin implements ElectricFuel {
    @Shadow @Final private BlockPos fuelPos;

    @Override
    public List<BlockPos> feheaters$positions() {
        return List.of(fuelPos);
    }

    /** Najpierw energia, potem zwykłe paliwo */
    @Inject(method = "findFuel", at = @At("HEAD"), cancellable = true)
    private void feheaters$useEnergy(boolean consume, CallbackInfoReturnable<Integer> cir) {
        int heat = feheaters$findEnergy(consume);
        if (heat > 0) {
            cir.setReturnValue(heat);
        }
    }
}
