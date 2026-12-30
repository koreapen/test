package com.deemo.fantasyclass.client;

import com.deemo.fantasyclass.ModPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FantasyClassClient implements ClientModInitializer {
    private static KeyBinding openBook;
    private static KeyBinding useAbility;

    @Override
    public void onInitializeClient() {
        openBook = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fantasyclass.open_book",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.fantasyclass"
        ));
        useAbility = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fantasyclass.use_ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.fantasyclass"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openBook.wasPressed()) {
                if (client.player != null) client.setScreen(new ClassSelectScreen());
            }
            while (useAbility.wasPressed()) {
                if (client.player != null && client.getNetworkHandler() != null) {
                    ModPackets.sendAbilityUse();
                }
            }
        });
    }
}
