package me.jamino.maphold.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerInputPacket;
import me.jamino.maphold.FreezeState;
import me.jamino.maphold.MapHoldConfig;
import java.util.HashSet;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Create drops out of controller mode (releasing every key) the moment any screen opens.
 * While the world map is open we instead keep re-sending the keys that were held, exactly like
 * Create does while you physically hold them, so the server never times them out. When the map
 * closes, Create's normal tick reads your real keyboard again and takes over.
 */
@Mixin(value = LinkedControllerClientHandler.class, remap = false)
public abstract class LinkedControllerClientHandlerMixin {
    @Shadow private static BlockPos lecternPos;
    @Shadow private static int packetCooldown;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private static void maphold$holdWhileMapOpen(CallbackInfo ci) {
        if (LinkedControllerClientHandler.MODE != LinkedControllerClientHandler.Mode.ACTIVE) return;
        if (!MapHoldConfig.holdController()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Also hold while the ESC that closed the map is still down: Create drops out of controller
        // mode whenever ESC is held with no screen open.
        boolean hold = FreezeState.frozenNow() || (mc.screen == null && FreezeState.escLatched());
        if (!hold) return;

        if (packetCooldown > 0) packetCooldown--;
        if (packetCooldown <= 0 && !LinkedControllerClientHandler.currentlyPressed.isEmpty()) {
            CatnipServices.NETWORK.sendToServer(new LinkedControllerInputPacket(
                    new HashSet<>(LinkedControllerClientHandler.currentlyPressed), true, lecternPos));
            packetCooldown = LinkedControllerClientHandler.PACKET_RATE;
        }
        ci.cancel();
    }
}
