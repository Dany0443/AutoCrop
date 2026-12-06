package com.danz.autocrop;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.level.Level;

/** Minecraft 1.17.1 API calls. */
final class MinecraftCompat {
    private MinecraftCompat() {}

    static KeyMapping registerCycleKey() {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "autocrop.keybind.cycle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(),
            "key.category.autocrop.keybind_category"));
    }

    static Component text(String key) { return new net.minecraft.network.chat.TranslatableComponent(key); }
    static boolean isClientSide(Level level) { return level.isClientSide; }

    static boolean isGameplayBlocked(Minecraft client) {
        return client.isPaused() || client.screen != null || client.getOverlay() != null;
    }

    static void showOverlayMessage(Minecraft client, Component message) {
        client.gui.setOverlayMessage(message, false);
    }

    static void swing(LocalPlayer player) { player.swing(InteractionHand.MAIN_HAND); }

    static void swapInventory(Minecraft client, int inventorySlot, int hotbarSlot) {
        if (client.player.containerMenu != client.player.inventoryMenu) return;
        client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId,
            inventorySlot, hotbarSlot, ClickType.SWAP, client.player);
    }
}
