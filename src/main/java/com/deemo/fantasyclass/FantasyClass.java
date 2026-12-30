package com.deemo.fantasyclass;

import net.fabricmc.api.ModInitializer;

public class FantasyClass implements ModInitializer {
    public static final String MOD_ID = "fantasyclass";

    @Override
    public void onInitialize() {
        ModPackets.registerServerReceivers();
        AbilityHandler.register();
    }
}
