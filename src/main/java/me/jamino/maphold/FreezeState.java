package me.jamino.maphold;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

/** Tracks whether a "freeze" screen (the world map) is open, and the ESC press that closes it. */
public final class FreezeState {
    private static final String DIORAMA_PACKAGE = "dev.diorama.";

    private static boolean wasFrozen;

    /** True while handling a raw key event that began while the map was open (the map may close mid-event). */
    private static boolean eventStartedFrozen;

    /** Set when ESC was pressed to close the map; stays set until ESC is physically released. */
    private static boolean escLatched;

    public static boolean isFreezeScreen(Screen screen) {
        if (screen == null) return false;
        if (MapHoldConfig.freezeDiorama() && screen.getClass().getName().startsWith(DIORAMA_PACKAGE)) return true;
        List<? extends String> patterns = MapHoldConfig.screens();
        for (Class<?> c = screen.getClass(); c != null && c != Screen.class && c != Object.class; c = c.getSuperclass()) {
            String name = c.getName();
            for (String pattern : patterns) {
                if (pattern.endsWith("*")) {
                    if (name.startsWith(pattern.substring(0, pattern.length() - 1))) return true;
                } else if (name.equals(pattern)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean frozenNow() {
        return isFreezeScreen(Minecraft.getInstance().screen);
    }

    /** Called at the very start of KeyboardHandler.keyPress, before the screen gets the key. */
    public static void onRawKey(int key, int action) {
        eventStartedFrozen = frozenNow();
        if (eventStartedFrozen && key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
            escLatched = true;
        }
    }

    /** The key event currently being processed started while the map was open. */
    public static boolean eventStartedFrozen() {
        return eventStartedFrozen;
    }

    /** ESC that closed the map is still being held down. */
    public static boolean escLatched() {
        if (escLatched && !InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_ESCAPE)) {
            escLatched = false;
        }
        return escLatched;
    }

    static void clientTick() {
        boolean frozen = frozenNow();
        escLatched();
        if (wasFrozen && !frozen && Compat.SIMULATED) TypewriterHold.onUnfreeze();
        wasFrozen = frozen;
    }

    private FreezeState() {}
}
