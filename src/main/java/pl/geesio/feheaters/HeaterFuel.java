package pl.geesio.feheaters;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.function.Supplier;

/** Pokazuje energię grzejnika jako zbiornik paliwa, 1 mB = 1 FE */
public class HeaterFuel implements IFluidHandler {
    private final HeaterEnergy energy;
    private final Supplier<? extends Fluid> fluid;
    private final Runnable onHeat;

    public HeaterFuel(HeaterEnergy energy, Supplier<? extends Fluid> fluid, Runnable onHeat) {
        this.energy = energy;
        this.fluid = fluid;
        this.onHeat = onHeat;
    }

    private FluidStack stack(int amount) {
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid.get(), amount);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return tank == 0 ? stack(energy.getEnergyStored()) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return tank == 0 ? energy.getMaxEnergyStored() : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return false;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    /**
     * Piec pobiera paliwo od razu, podając jego rodzaj. Wszystko inne (wiadra, przenośne zbiorniki, pompy) najpierw
     * sprawdza, ile może wziąć, więc pusta odpowiedź na próbę nie pozwala wynieść energii jako płynu.
     */
    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (action.simulate() || !resource.is(fluid.get())) {
            return FluidStack.EMPTY;
        }
        int taken = energy.consume(resource.getAmount());
        if (taken > 0) {
            onHeat.run();
        }
        return stack(taken);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
