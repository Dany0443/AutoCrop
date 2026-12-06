package com.danz.autocrop;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;

/** Minecraft 1.21.11 API calls; gameplay behavior stays in shared sources. */
final class MinecraftCompat {
    private MinecraftCompat() {}

    static KeyMapping registerCycleKey() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autocrop", "keybind_category"));
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "autocrop.keybind.cycle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));
    }

    static boolean isGameplayBlocked(Minecraft client) {
        return client.isPaused() || client.screen != null || client.getOverlay() != null;
    }

    static void showOverlayMessage(Minecraft client, Component message) {
        client.gui.setOverlayMessage(message, false);
    }

    static void swing(LocalPlayer player) {
        player.swing(InteractionHand.MAIN_HAND);
    }

    static void swapInventory(Minecraft client, int inventorySlot, int hotbarSlot) {
        if (client.player.containerMenu != client.player.inventoryMenu) return;
        client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId,
            inventorySlot, hotbarSlot, ClickType.SWAP, client.player);
    }
}
