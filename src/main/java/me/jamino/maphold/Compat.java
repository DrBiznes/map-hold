package me.jamino.maphold;

import net.neoforged.fml.loading.LoadingModList;

public final class Compat {
    public static final boolean CREATE = loaded("create");
    public static final boolean SIMULATED = loaded("simulated");

    public static boolean loaded(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    private Compat() {}
}
