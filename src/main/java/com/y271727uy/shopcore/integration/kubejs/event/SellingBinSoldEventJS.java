package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.economic.tax.TaxQuote;
import com.y271727uy.shopcore.api.gameplay.sellingbin.event.SellingBinSoldEvent;
import dev.latvian.mods.kubejs.event.EventJS;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** {@code sellingBinSold}: one selling bin slot sold. */
public class SellingBinSoldEventJS extends EventJS {
    private final SellingBinSoldEvent event;

    public SellingBinSoldEventJS(SellingBinSoldEvent event) {
        this.event = event;
    }

    public ServerLevel getLevel() {
        return event.level();
    }

    public BlockPos getPos() {
        return event.pos();
    }

    public ResourceLocation getRecipeId() {
        return event.recipeId();
    }

    /** The goods consumed (copy, with the consumed count). */
    public ItemStack getSold() {
        return event.sold();
    }

    public int getBatches() {
        return event.batches();
    }

    /** The currency produced, before tax (copy). */
    public ItemStack getOutput() {
        return event.output();
    }

    /** The account paid, or null when the bin is unbound. */
    @Nullable
    public UUID getBoundAccount() {
        return event.boundAccount().orElse(null);
    }

    /** The tax withheld, or null when nothing was deposited. */
    @Nullable
    public TaxQuote getTax() {
        return event.tax().orElse(null);
    }
}
