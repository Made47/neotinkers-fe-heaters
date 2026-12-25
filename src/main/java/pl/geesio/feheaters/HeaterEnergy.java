package pl.geesio.feheaters;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** Bufor grzejnika. Z zewnątrz można tylko wkładać; energię zużywa jedynie piec, przez {@link ElectricBurner}. */
public abstract class HeaterEnergy implements IEnergyStorage {
    private int stored;

    protected abstract int capacity();

    protected abstract int maxInput();

    protected abstract void onChanged();

    /** Piec właśnie pobrał energię */
    protected abstract void onHeat();

    public void load(int stored) {
        this.stored = Math.max(0, stored);
    }

    /** Pobiera na ogrzewanie, zwraca ile faktycznie jest */
    public int consume(int amount) {
        int taken = Math.min(stored, Math.max(0, amount));
        if (taken > 0) {
            stored -= taken;
            onChanged();
            onHeat();
        }
        return taken;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        // po zmniejszeniu pojemności w configu może być zapisane więcej, niż się mieści
        int room = Math.max(0, capacity() - stored);
        int received = Math.max(0, Math.min(room, Math.min(maxInput(), toReceive)));
        if (!simulate && received > 0) {
            stored += received;
            onChanged();
        }
        return received;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return stored;
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity();
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
