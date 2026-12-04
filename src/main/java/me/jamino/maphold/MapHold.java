package me.jamino.maphold;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = MapHold.MODID, dist = Dist.CLIENT)
public final class MapHold {
    public static final String MODID = "maphold";

    public MapHold(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, MapHoldConfig.SPEC);
        // Config button in the Mods list, using NeoForge's built-in config screen.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, e -> FreezeState.clientTick());
    }
}
