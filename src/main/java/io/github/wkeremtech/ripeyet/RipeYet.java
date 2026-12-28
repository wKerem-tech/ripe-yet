package io.github.wkeremtech.ripeyet;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class RipeYet implements ClientModInitializer {
    public static final String ID = "ripe-yet";

    private static final class Settings {
        boolean shown = true;
    }

    private static KeyMapping toggle;
    private static Settings settings = new Settings();
    private static Reading reading;
    private static BlockState shown;

    @Override
    public void onInitializeClient() {
        settings = Store.load(Places.config("settings.json"), Settings.class, Settings::new);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        toggle = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.ripe-yet.toggle", InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(RipeYet::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "reading"), RipeYet::draw);
    }

    /** What is on screen right now, or null. */
    public static Reading current() {
        return reading;
    }

    private static void tick(Minecraft mc) {
        while (toggle.consumeClick()) {
            settings.shown = !settings.shown;
            Store.save(Places.config("settings.json"), settings);
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.translatable(settings.shown ? "ripe-yet.on" : "ripe-yet.off"), true);
            }
        }
        reading = null;
        shown = null;
        if (!settings.shown || mc.level == null || mc.player == null) return;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            shown = mc.level.getBlockState(hit.getBlockPos());
            reading = Reading.of(shown);
        }
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Reading now = reading;
        if (now == null || shown == null || mc.options.hideGui || mc.screen != null) return;
        Component name = shown.getBlock().getName();
        int width = Math.max(mc.font.width(name), mc.font.width(now.text())) + 10;
        int height = now.max() > 0 ? 30 : 25;
        int x = g.guiWidth() / 2 + 12;
        int y = g.guiHeight() / 2 + 8;
        int color = now.done() ? 0xFF7CE06A : 0xFFFFD866;
        g.fill(x, y, x + width, y + height, 0x90101418);
        g.drawString(mc.font, name, x + 5, y + 4, 0xFFFFFFFF);
        g.drawString(mc.font, now.text(), x + 5, y + 14, now.max() > 0 ? color : 0xFFD0D0D0);
        if (now.max() > 0) {
            int full = width - 10;
            g.fill(x + 5, y + 25, x + 5 + full, y + 27, 0xFF30363C);
            g.fill(x + 5, y + 25, x + 5 + full * Math.min(now.value(), now.max()) / now.max(), y + 27, color);
        }
    }
}
