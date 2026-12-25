package pl.geesio.feheaters.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.geesio.feheaters.ElectricFuel;
import slimeknights.tconstruct.smeltery.block.entity.module.MultitankFuelModule;

import java.util.List;
import java.util.function.Supplier;

/** Smeltery i foundry: grzejniki w ścianach */
@Mixin(MultitankFuelModule.class)
public abstract class MultitankFuelModuleMixin implements ElectricFuel {
    @Shadow @Final private Supplier<List<BlockPos>> tankSupplier;

    @Override
    public List<BlockPos> feheaters$positions() {
        return tankSupplier.get();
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
