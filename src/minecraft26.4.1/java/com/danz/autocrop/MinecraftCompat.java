package com.danz.autocrop;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.component.SwingAnimation;

/** Minecraft 26.4.1 API calls; gameplay behavior stays in shared sources. */
final class MinecraftCompat {
    private MinecraftCompat() {}

    static KeyMapping registerCycleKey() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autocrop", "keybind_category"));
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "autocrop.keybind.cycle", InputConstants.UNKNOWN.getValue(), category));
    }

    static boolean isGameplayBlocked(Minecraft client) {
        return client.isPaused() || client.gui.screen() != null || client.gui.overlay() != null;
    }

    static void showOverlayMessage(Minecraft client, Component message) {
        client.gui.hud.setOverlayMessage(message, false);
    }

    static void swing(LocalPlayer player) {
        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
    }

    static void swapInventory(Minecraft client, int inventorySlot, int hotbarSlot) {
        if (client.player.containerMenu != client.player.inventoryMenu) return;
        client.gameMode.handleContainerInput(client.player.inventoryMenu.containerId,
            inventorySlot, hotbarSlot, ContainerInput.SWAP, client.player);
    }
}
