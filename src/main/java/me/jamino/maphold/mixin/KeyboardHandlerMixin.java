package me.jamino.maphold.mixin;

import me.jamino.maphold.FreezeState;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records whether the map was open when a key event began. Pressing ESC on the map closes it
 * before the typewriter / controller ever see the key, so without this they think ESC was pressed
 * in-world and drop control.
 */
@Mixin(value = KeyboardHandler.class, remap = false)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void maphold$recordFrozen(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (window == Minecraft.getInstance().getWindow().getWindow()) {
            FreezeState.onRawKey(key, action);
        }
    }
}
