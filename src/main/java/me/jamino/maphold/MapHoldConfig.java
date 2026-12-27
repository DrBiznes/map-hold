package me.jamino.maphold;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class MapHoldConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue HOLD_CONTROLLER;
    private static final ModConfigSpec.BooleanValue HOLD_TYPEWRITER;
    private static final ModConfigSpec.BooleanValue FREEZE_DIORAMA;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SCREENS;
    private static final List<String> DEFAULT_SCREENS = List.of("xaero.map.gui.*");

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        HOLD_CONTROLLER = b.comment("Keep Create Linked Controller inputs held while a map screen is open")
                .define("holdLinkedController", true);
        HOLD_TYPEWRITER = b.comment("Keep the Aeronautics Linked Typewriter connected (keys held) while a map screen is open")
                .define("holdLinkedTypewriter", true);
        // Its own option rather than a freezeScreens default: config files written before Diorama support
        // already contain a freezeScreens list, so a new default there would never reach them.
        FREEZE_DIORAMA = b.comment("Freeze inputs on Diorama's screens (map, waypoints, settings), in addition to freezeScreens")
                .define("freezeDiorama", true);
        SCREENS = b.comment("Screen classes that freeze inputs instead of releasing them.",
                        "Exact class names, or a package prefix ending in '*' (e.g. xaero.map.gui.*).",
                        "Subclasses of a listed class also match.")
                .defineListAllowEmpty("freezeScreens", DEFAULT_SCREENS, () -> "", o -> o instanceof String);
        SPEC = b.build();
    }

    public static boolean holdController() {
        return !SPEC.isLoaded() || HOLD_CONTROLLER.get();
    }

    public static boolean holdTypewriter() {
        return !SPEC.isLoaded() || HOLD_TYPEWRITER.get();
    }

    public static boolean freezeDiorama() {
        return !SPEC.isLoaded() || FREEZE_DIORAMA.get();
    }

    public static List<? extends String> screens() {
        return SPEC.isLoaded() ? SCREENS.get() : DEFAULT_SCREENS;
    }

    private MapHoldConfig() {}
}
