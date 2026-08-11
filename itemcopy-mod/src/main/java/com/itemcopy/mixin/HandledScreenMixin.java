package com.itemcopy.mixin;

import com.itemcopy.FocusedSlotAccessor;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin implements FocusedSlotAccessor {

    @Shadow
    protected Slot focusedSlot;

    @Override
    public Slot getFocusedSlot() {
        return this.focusedSlot;
    }
}
