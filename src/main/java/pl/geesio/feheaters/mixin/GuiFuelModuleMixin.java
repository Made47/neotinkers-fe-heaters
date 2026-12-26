package pl.geesio.feheaters.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.geesio.feheaters.ElectricBurner;
import pl.geesio.feheaters.ElectricFuel;
import pl.geesio.feheaters.HeaterConfig;
import slimeknights.tconstruct.smeltery.block.entity.module.FuelModule;
import slimeknights.tconstruct.smeltery.block.entity.module.FuelModule.FuelInfo;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiFuelModule;

import java.util.List;

/** Pasek energii w miejscu paliwa */
@Mixin(GuiFuelModule.class)
public abstract class GuiFuelModuleMixin {
    @Unique
    private static final int[] FEHEATERS$STRIPES = {0xFFD8140E, 0xFF8A0806};

    @Shadow @Final private AbstractContainerScreen<?> screen;
    @Shadow @Final private FuelModule fuelModule;
    @Shadow @Final private int x;
    @Shadow @Final private int y;
    @Shadow @Final private int width;
    @Shadow @Final private int height;
    @Shadow @Final private boolean hasFuelSlot;

    @Unique private boolean feheaters$visible;
    @Unique private long feheaters$stored;
    @Unique private long feheaters$capacity;

    @Shadow
    public abstract boolean isHovered(int checkX, int checkY);

    /** Gdy grzejniki mają energię, zasłaniają zwykłe paliwo, bo są zużywane pierwsze */
    @WrapOperation(method = "draw", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/smeltery/block/entity/module/FuelModule;getFuelInfo()Lslimeknights/tconstruct/smeltery/block/entity/module/FuelModule$FuelInfo;"))
    private FuelInfo feheaters$hideFluid(FuelModule module, Operation<FuelInfo> original) {
        FuelInfo info = original.call(module);
        var heaters = ElectricFuel.heaters(Minecraft.getInstance().level, ((ElectricFuel) module).feheaters$positions());
        feheaters$stored = ElectricBurner.stored(heaters);
        feheaters$capacity = ElectricBurner.capacity(heaters);
        feheaters$visible = !heaters.isEmpty() && (feheaters$stored > 0 || info.isEmpty() && !info.isItem());
        return feheaters$visible ? FuelInfo.EMPTY : info;
    }

    @Inject(method = "draw", at = @At("TAIL"))
    private void feheaters$drawEnergy(GuiGraphics graphics, CallbackInfo ci) {
        if (hasFuelSlot || !feheaters$visible || feheaters$stored <= 0) {
            return;
        }
        int filled = (int) Math.clamp(height * feheaters$stored / Math.max(1, feheaters$capacity), 1, height);
        int left = screen.getGuiLeft() + x;
        int bottom = screen.getGuiTop() + y + height;
        for (int row = 1; row <= filled; row++) {
            graphics.fill(left, bottom - row, left + width, bottom - row + 1, FEHEATERS$STRIPES[row % 2]);
        }
    }

    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true)
    private void feheaters$energyTooltip(GuiGraphics graphics, int mouseX, int mouseY, boolean hasTank, CallbackInfo ci) {
        if (!hasFuelSlot && feheaters$visible && isHovered(mouseX - screen.getGuiLeft(), mouseY - screen.getGuiTop())) {
            graphics.renderComponentTooltip(Minecraft.getInstance().font, List.of(
                Component.translatable("message.tconstructfeheaters.energy", String.format("%,d", feheaters$stored), String.format("%,d", feheaters$capacity)),
                Component.translatable("gui.tconstruct.melting.fuel.temperature", HeaterConfig.TEMPERATURE.get()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
            ), mouseX, mouseY);
            ci.cancel();
        }
    }
}
