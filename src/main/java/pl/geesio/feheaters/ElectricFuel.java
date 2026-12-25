package pl.geesio.feheaters;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Dodawane mixinem do modułów paliwa Tinkers' */
public interface ElectricFuel {
    /** Miejsca, w których piec szuka paliwa */
    List<BlockPos> feheaters$positions();

    /** Temperatura z grzejników albo 0, gdy trzeba użyć innego paliwa */
    int feheaters$findEnergy(boolean consume);

    static List<HeaterEnergy> heaters(Level level, List<BlockPos> positions) {
        List<HeaterEnergy> heaters = new ArrayList<>();
        if (level != null) {
            for (BlockPos pos : positions) {
                if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof ElectricHeaterBlockEntity heater) {
                    heaters.add(heater.getEnergy());
                }
            }
        }
        return heaters;
    }
}
