package me.jamino.maphold.mixin;

import me.jamino.maphold.FreezeState;
import me.jamino.maphold.MapHoldConfig;
import me.jamino.maphold.TypewriterHold;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterInteractionHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LinkedTypewriterInteractionHandler.class, remap = false)
public abstract class LinkedTypewriterInteractionHandlerMixin {

    /** The typewriter disconnects you whenever any screen is open; pretend none is open for the map. */
    @Redirect(method = "tick", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"))
    private static Screen maphold$ignoreMapScreen(Minecraft mc) {
        Screen screen = mc.screen;
        if (MapHoldConfig.holdTypewriter() && FreezeState.isFreezeScreen(screen)) return null;
        return screen;
    }

    @Inject(method = "onKeyPress", at = @At("HEAD"), cancellable = true)
    private static void maphold$onKeyPress(int key, int scancode, int action, int mods, CallbackInfo ci) {
        if (TypewriterHold.handleKey(key, scancode, action)) ci.cancel();
    }
}
