package pl.geesio.feheaters;

import java.util.List;

/**
 * Zasilanie jednego pieca prosto z grzejników. Piec co 4 ticki zużywa tyle jednostek ciepła, ile wynika z jego
 * wielkości, i dokładnie za tyle płaci. Czego nie ma w buforach, spłaca przed kolejnym grzaniem.
 */
public class ElectricBurner {
    /** Piec grzeje raz na 4 ticki; odstęp z zapasem, żeby płomień w oknie nie migał między cyklami */
    private static final int FLAME_TIME = 8;

    private boolean burning;
    private long owed;
    private long flameUntil = Long.MIN_VALUE;

    /** Czy starczy energii, żeby grzać: spłaca dług i sprawdza koszt jednej jednostki ciepła */
    public boolean canHeat(List<? extends HeaterEnergy> heaters, int unitCost) {
        owed -= take(heaters, owed);
        return owed == 0 && stored(heaters) >= unitCost;
    }

    public void start(long time) {
        burning = true;
        flameUntil = time + FLAME_TIME;
    }

    /** Opłaca zużyte ciepło, jeśli pochodziło z grzejników, a nie z innego paliwa */
    public void pay(List<? extends HeaterEnergy> heaters, int units, int unitCost) {
        if (burning) {
            burning = false;
            owed += (long) units * unitCost;
            owed -= take(heaters, owed);
        }
    }

    public boolean hasFlame(long time) {
        return time < flameUntil;
    }

    private static long take(List<? extends HeaterEnergy> heaters, long amount) {
        long taken = 0;
        for (HeaterEnergy heater : heaters) {
            if (taken >= amount) {
                break;
            }
            taken += heater.consume((int) Math.min(Integer.MAX_VALUE, amount - taken));
        }
        return taken;
    }

    public static long stored(List<? extends HeaterEnergy> heaters) {
        return heaters.stream().mapToLong(HeaterEnergy::getEnergyStored).sum();
    }

    public static long capacity(List<? extends HeaterEnergy> heaters) {
        return heaters.stream().mapToLong(HeaterEnergy::getMaxEnergyStored).sum();
    }
}
