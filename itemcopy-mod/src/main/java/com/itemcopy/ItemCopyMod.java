package com.itemcopy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemCopyMod implements ClientModInitializer {

    public static final String MOD_ID = "itemcopy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static KeyBinding copyKey;
    public static KeyBinding pasteKey;

    @Override
    public void onInitializeClient() {
        copyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.itemcopy.copy",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.itemcopy.keys"
        ));

        pasteKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.itemcopy.paste",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.itemcopy.keys"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (copyKey.wasPressed()) {
                ItemCopyHandler.handleCopy(client);
            }
            if (pasteKey.wasPressed()) {
                ItemCopyHandler.handlePaste(client);
            }
        });

        LOGGER.info("ItemCopy mod loaded. C = kopyala, V = yapistir.");
    }
}
