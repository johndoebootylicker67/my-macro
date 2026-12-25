package com.crystalmacro;

import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private final Config c;
    private int row;

    MenuScreen(Config config) {
        super(Component.literal("Crystal Macro"));
        this.c = config;
    }

    @Override
    protected void init() {
        row = 0;
        option(() -> "Crystal Macro: " + onOff(c.enabled), () -> c.enabled = !c.enabled);
        option(() -> "Mode: " + (c.holdMode ? "Hold" : "Toggle"), () -> c.holdMode = !c.holdMode);
        option(() -> "Auto place: " + onOff(c.autoPlace), () -> c.autoPlace = !c.autoPlace);
        option(() -> "Auto break: " + onOff(c.autoBreak), () -> c.autoBreak = !c.autoBreak);
        option(() -> "Allow all servers: " + onOff(c.allowAllServers), () -> c.allowAllServers = !c.allowAllServers);
        option(() -> "Place delay: " + c.placeDelay + " ticks", () -> c.placeDelay = c.placeDelay % 20 + 1);
        option(() -> "Break delay: " + c.breakDelay + " ticks", () -> c.breakDelay = c.breakDelay % 20 + 1);
        option(() -> "Stop at health: " + (int) c.stopHealth, () -> c.stopHealth = (c.stopHealth + 2) % 20);
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void option(Supplier<String> label, Runnable change) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), button -> {
            change.run();
            c.save();
            button.setMessage(Component.literal(label.get()));
        }).bounds(width / 2 - 100, height / 2 - 84 + row++ * 24, 200, 20).build());
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
