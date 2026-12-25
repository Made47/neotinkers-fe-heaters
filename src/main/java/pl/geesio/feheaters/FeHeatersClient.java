package pl.geesio.feheaters;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = FeHeaters.MOD_ID, dist = Dist.CLIENT)
public class FeHeatersClient {
    private static final ResourceLocation ENERGY_TEXTURE = ResourceLocation.fromNamespaceAndPath(FeHeaters.MOD_ID, "block/energy");

    public FeHeatersClient(IEventBus bus) {
        bus.addListener(FeHeatersClient::registerExtensions);
    }

    private static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ENERGY_TEXTURE;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ENERGY_TEXTURE;
            }
        }, FeHeaters.ENERGY_TYPE.get());
    }
}
