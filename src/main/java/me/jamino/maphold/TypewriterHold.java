package me.jamino.maphold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterInteractionHandler;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Typewriter input is event based (press / release packets) and the server keeps a key held until it
 * gets a release. So while the map is open we swallow key events (the "autopilot" keeps whatever was
 * held), and when the map closes we reconcile: release keys you let go of, press keys you now hold.
 */
public final class TypewriterHold {
    private static final Int2IntOpenHashMap HELD = new Int2IntOpenHashMap();
    private static boolean reconciling;

    private static boolean active() {
        return LinkedTypewriterInteractionHandler.getMode() == LinkedTypewriterInteractionHandler.Mode.ACTIVE;
    }

    /** @return true if the key event should be swallowed. */
    public static boolean handleKey(int key, int scancode, int action) {
        if (reconciling || !MapHoldConfig.holdTypewriter()) return false;
        if (!active()) {
            HELD.clear();
            return false;
        }
        // Swallow keys while the map is open, including the key that closes it (the map closes
        // before the typewriter sees the event, so check the state from the start of the event).
        if (FreezeState.frozenNow() || FreezeState.eventStartedFrozen()) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            // The ESC that closed the map (and its repeats while held) must not kick you off.
            if (FreezeState.escLatched()) return true;
            // An ESC release never disconnects; in the original mod only the press is meant to.
            if (action == GLFW.GLFW_RELEASE) return true;
        }
        if (action == GLFW.GLFW_PRESS) HELD.put(key, scancode);
        else if (action == GLFW.GLFW_RELEASE) HELD.remove(key);
        return false;
    }

    static void onUnfreeze() {
        if (!MapHoldConfig.holdTypewriter()) return;
        if (!active()) {
            HELD.clear();
            return;
        }
        long window = Minecraft.getInstance().getWindow().getWindow();
        reconciling = true;
        try {
            for (Int2IntMap.Entry e : new Int2IntOpenHashMap(HELD).int2IntEntrySet()) {
                int key = e.getIntKey();
                if (!InputConstants.isKeyDown(window, key)) {
                    LinkedTypewriterInteractionHandler.onKeyPress(key, e.getIntValue(), GLFW.GLFW_RELEASE, 0);
                    HELD.remove(key);
                }
            }
            for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
                if (key == GLFW.GLFW_KEY_ESCAPE || HELD.containsKey(key)) continue;
                if (!active()) break;
                if (InputConstants.isKeyDown(window, key)) {
                    int sc = GLFW.glfwGetKeyScancode(key);
                    LinkedTypewriterInteractionHandler.onKeyPress(key, sc, GLFW.GLFW_PRESS, 0);
                    HELD.put(key, sc);
                }
            }
        } finally {
            reconciling = false;
        }
    }

    private TypewriterHold() {}
}
