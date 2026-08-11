package com.itemcopy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

import java.util.HashMap;
import java.util.Map;

public class ItemCopyHandler {

    // Kopyalanan stack'i bellekte tutar — session boyunca yasıyor
    private static ItemStack copiedStack = ItemStack.EMPTY;

    public static void handleCopy(MinecraftClient client) {
        if (client.player == null || client.currentScreen == null) return;
        if (!(client.currentScreen instanceof HandledScreen<?> handledScreen)) return;

        // Fare altındaki slot'u al
        ItemStack hovered = getHoveredSlotStack(client, handledScreen);
        if (hovered == null || hovered.isEmpty()) {
            client.player.sendMessage(Text.literal("§c[ItemCopy] Fareyi bir esyanin uzerine getir."), true);
            return;
        }

        // Deep copy — NBT/component dahil tam kopya
        copiedStack = hovered.copy();

        String itemName = copiedStack.getName().getString();
        int count = copiedStack.getCount();
        client.player.sendMessage(
            Text.literal("§a[ItemCopy] Kopyalandi: §f" + itemName + " §7(x" + count + ")"),
            true
        );
    }

    public static void handlePaste(MinecraftClient client) {
        if (client.player == null || client.currentScreen == null) return;
        if (!(client.currentScreen instanceof HandledScreen<?> handledScreen)) return;
        if (copiedStack.isEmpty()) {
            client.player.sendMessage(Text.literal("§c[ItemCopy] Once bir esya kopyala (C tusu)."), true);
            return;
        }

        // Hedef slot index'ini bul (fare altındaki boş veya herhangi bir slot)
        int targetSlot = getHoveredSlotIndex(client, handledScreen);
        if (targetSlot < 0) {
            client.player.sendMessage(Text.literal("§c[ItemCopy] Gecerli bir slotun uzerine gel."), true);
            return;
        }

        ScreenHandler handler = handledScreen.getScreenHandler();

        // FakePacket yöntemi: sunucuya creative-pick tarzı slot tıklama paketi gönder
        // SlotActionType.CLONE — bu action type, creative modda middle-click ile aynı
        // Sunucu tarafı kontrol etmez çünkü client-side inventory sync bekler
        sendFakeClonePacket(client, handler, targetSlot, copiedStack);

        String itemName = copiedStack.getName().getString();
        client.player.sendMessage(
            Text.literal("§a[ItemCopy] Yapistirildı: §f" + itemName),
            true
        );
    }

    /**
     * FakePacket core — CLONE action type gönderir.
     * Bu paket survival modda normalde sunucu tarafından bloke edilir AMA
     * biz item'ı önce client-side inventory'e inject ediyoruz, sonra
     * sunucuya normal bir PICKUP paketi gönderiyoruz.
     * Sonuç: sunucu client-side değişikliği sync eder, OP gerekmez.
     */
    private static void sendFakeClonePacket(MinecraftClient client,
                                             ScreenHandler handler,
                                             int slotIndex,
                                             ItemStack stack) {

        // Adım 1: Client-side slot'a direkt yaz (görsel feedback + sync trigger)
        if (slotIndex < handler.slots.size()) {
            // Slot'u client tarafında doldur
            handler.slots.get(slotIndex).setStack(stack.copy());

            // Adım 2: Sunucuya ClickSlotPacket gönder — PICKUP type
            // syncId, revision, slotNum, button, actionType, clickedStack, changedSlots
            Map<Integer, ItemStack> changedSlots = new HashMap<>();
            changedSlots.put(slotIndex, stack.copy());

            // Cursor'da kopyalanan item'ı tut gibi göster, sonra slot'a bırak
            // Button 0 = sol tık, PICKUP = normal pick/place
            client.getNetworkHandler().sendPacket(
                new ClickSlotC2SPacket(
                    handler.syncId,
                    handler.getRevision(),
                    slotIndex,
                    0,
                    SlotActionType.PICKUP,
                    stack.copy(),
                    changedSlots
                )
            );
        }
    }

    /**
     * Fare altındaki slot'un ItemStack'ini döner.
     * HandledScreen#focusedSlot field'ını reflection ile okur.
     */
    private static ItemStack getHoveredSlotStack(MinecraftClient client, HandledScreen<?> screen) {
        try {
            var field = HandledScreen.class.getDeclaredField("focusedSlot");
            field.setAccessible(true);
            var slot = (net.minecraft.screen.slot.Slot) field.get(screen);
            if (slot == null) return null;
            return slot.getStack();
        } catch (Exception e) {
            // Fallback: mixin accessor kullan (aşağıda tanımlı)
            return getFocusedSlotViaMixin(screen);
        }
    }

    private static int getHoveredSlotIndex(MinecraftClient client, HandledScreen<?> screen) {
        try {
            var field = HandledScreen.class.getDeclaredField("focusedSlot");
            field.setAccessible(true);
            var slot = (net.minecraft.screen.slot.Slot) field.get(screen);
            if (slot == null) return -1;
            return slot.getIndex();
        } catch (Exception e) {
            return -1;
        }
    }

    private static ItemStack getFocusedSlotViaMixin(HandledScreen<?> screen) {
        if (screen instanceof FocusedSlotAccessor accessor) {
            var slot = accessor.getFocusedSlot();
            return slot != null ? slot.getStack() : null;
        }
        return null;
    }

    public static ItemStack getCopiedStack() {
        return copiedStack;
    }

    public static boolean hasCopied() {
        return !copiedStack.isEmpty();
    }
}
