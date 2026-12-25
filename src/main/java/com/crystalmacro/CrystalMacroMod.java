package com.crystalmacro;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CrystalMacroMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config config = Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("crystalmacro", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crystalmacro.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        KeyMapping macro = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crystalmacro.crystal", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        CrystalMacro module = new CrystalMacro(config, macro);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen(config));
            }
            module.tick(mc);
        });
    }
}
