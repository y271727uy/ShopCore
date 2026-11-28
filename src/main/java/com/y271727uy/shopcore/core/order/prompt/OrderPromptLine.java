package com.y271727uy.shopcore.core.order.prompt;

import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * @param count     requested amount
 * @param delivered amount delivered so far, 0..count
 */
public record OrderPromptLine(
        ItemStack displayStack,
        int count,
        String text,
        boolean completed,
        int delivered
) {
    public OrderPromptLine(ItemStack displayStack, int count, String text, boolean completed) {
        this(displayStack, count, text, completed, 0);
    }

    public OrderPromptLine {
        displayStack = Objects.requireNonNull(displayStack, "displayStack").copy();
        if (displayStack.isEmpty()) {
            throw new IllegalArgumentException("displayStack cannot be empty");
        }
        if (count < 1) {
            throw new IllegalArgumentException("count must be at least 1");
        }
        if (delivered < 0 || delivered > count) {
            throw new IllegalArgumentException("delivered must be in [0, count]");
        }
        text = Objects.requireNonNullElse(text, "");
    }
}
