package com.y271727uy.shopcore.api.gameplay.sellingbin.event;

import com.y271727uy.shopcore.api.economic.tax.TaxQuote;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Posted on the Forge event bus after a selling bin sold one slot's goods: the input is consumed, the output is
 * paid (to the bound account, or into the bin) and the market is updated. Informational, not cancellable.
 * Item stacks are copies.
 */
public final class SellingBinSoldEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final ResourceLocation recipeId;
    private final ItemStack sold;
    private final int batches;
    private final ItemStack output;
    private final UUID boundAccount;
    private final TaxQuote tax;

    public SellingBinSoldEvent(ServerLevel level, BlockPos pos, ResourceLocation recipeId, ItemStack sold, int batches,
                               ItemStack output, UUID boundAccount, TaxQuote tax) {
        this.level = Objects.requireNonNull(level, "level");
        this.pos = Objects.requireNonNull(pos, "pos").immutable();
        this.recipeId = Objects.requireNonNull(recipeId, "recipeId");
        this.sold = Objects.requireNonNull(sold, "sold").copy();
        this.batches = batches;
        this.output = Objects.requireNonNull(output, "output").copy();
        this.boundAccount = boundAccount;
        this.tax = tax;
    }

    public ServerLevel level() {
        return level;
    }

    /** The selling bin's position. */
    public BlockPos pos() {
        return pos;
    }

    /** The selling bin recipe that priced the sale. */
    public ResourceLocation recipeId() {
        return recipeId;
    }

    /** The goods consumed, with the consumed count. */
    public ItemStack sold() {
        return sold.copy();
    }

    /** How many recipe batches were sold (consumed count / the recipe's input count). */
    public int batches() {
        return batches;
    }

    /** The currency produced, before tax. */
    public ItemStack output() {
        return output.copy();
    }

    /** The account the revenue was deposited to; empty when the bin is unbound and the output went into the bin. */
    public Optional<UUID> boundAccount() {
        return Optional.ofNullable(boundAccount);
    }

    /** The tax withheld from the deposit; empty when the output went into the bin untaxed. */
    public Optional<TaxQuote> tax() {
        return Optional.ofNullable(tax);
    }
}
