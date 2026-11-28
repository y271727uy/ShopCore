package com.y271727uy.shopcore.core.menu.config;

import com.y271727uy.shopcore.all.ModMenus;
import com.y271727uy.shopcore.api.component.menu.PlayerConfiguredMenu;
import com.y271727uy.shopcore.api.shop.ShopRuntimeHost;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * Shop menu screen with record slots, in the style of Create's filters: clicking a slot with an item records a
 * one-item copy and leaves the held item untouched; clicking with an empty hand clears the slot. Items are never
 * stored. Changes are written to the shop runtime immediately (server side).
 */
public class ShopMenuConfigMenu extends AbstractContainerMenu {
    public static final int ROWS = 3;
    public static final int RECORD_SLOTS = PlayerConfiguredMenu.SLOTS;

    private final Container records;
    private final ContainerLevelAccess access;

    /** Client side, created from the open-screen packet. */
    public ShopMenuConfigMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
        this(containerId, inventory, new SimpleContainer(RECORD_SLOTS), ContainerLevelAccess.NULL);
        data.readBlockPos();
    }

    private ShopMenuConfigMenu(int containerId, Inventory inventory, Container records, ContainerLevelAccess access) {
        super(ModMenus.SHOP_MENU_CONFIG.get(), containerId);
        this.records = records;
        this.access = access;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new RecordSlot(records, column + row * 9, 8 + column * 18, 18 + row * 18));
            }
        }
        // Same player inventory layout as a vanilla three-row chest.
        int offset = (ROWS - 4) * 18;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 103 + row * 18 + offset));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 161 + offset));
        }
    }

    /**
     * Opens the menu screen of a shop with a player-configured menu.
     * Returns false if the block entity is not such a shop.
     */
    public static boolean open(ServerPlayer player, BlockEntity host, Component title) {
        if (!(host instanceof ShopRuntimeHost shop) || !shop.shopRuntime().playerConfiguredMenu()) {
            return false;
        }
        BlockPos pos = host.getBlockPos();
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (containerId, inventory, opener) -> server(containerId, inventory, host, shop), title), pos);
        return true;
    }

    private static ShopMenuConfigMenu server(int containerId, Inventory inventory, BlockEntity host,
                                             ShopRuntimeHost shop) {
        SimpleContainer records = new SimpleContainer(RECORD_SLOTS);
        List<ItemStack> recorded = shop.shopRuntime().recordedMenu();
        for (int slot = 0; slot < Math.min(RECORD_SLOTS, recorded.size()); slot++) {
            records.setItem(slot, recorded.get(slot));
        }
        records.addListener(changed -> shop.shopRuntime().setRecordedMenu(contents(changed)));
        return new ShopMenuConfigMenu(containerId, inventory, records,
                ContainerLevelAccess.create(host.getLevel(), host.getBlockPos()));
    }

    private static List<ItemStack> contents(Container container) {
        List<ItemStack> items = new ArrayList<>(container.getContainerSize());
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            items.add(container.getItem(slot));
        }
        return items;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId < 0 || slotId >= RECORD_SLOTS) {
            super.clicked(slotId, button, clickType, player);
            return;
        }
        Slot slot = slots.get(slotId);
        switch (clickType) {
            case PICKUP -> {
                ItemStack carried = getCarried();
                slot.set(carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
            }
            // Number keys record the matching hotbar item (or clear when that hotbar slot is empty).
            case SWAP -> {
                ItemStack hotbar = player.getInventory().getItem(button);
                slot.set(hotbar.isEmpty() ? ItemStack.EMPTY : hotbar.copyWithCount(1));
            }
            case QUICK_MOVE, THROW -> slot.set(ItemStack.EMPTY);
            default -> {
                // CLONE, PICKUP_ALL and QUICK_CRAFT never move items into or out of record slots.
            }
        }
    }

    /** Shift-clicking an inventory item records it in the first empty slot, unless already recorded. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < RECORD_SLOTS) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slots.get(index).getItem();
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int empty = -1;
        for (int slot = 0; slot < RECORD_SLOTS; slot++) {
            ItemStack recorded = records.getItem(slot);
            if (ItemStack.isSameItemSameTags(recorded, stack)) {
                return ItemStack.EMPTY;
            }
            if (empty < 0 && recorded.isEmpty()) {
                empty = slot;
            }
        }
        if (empty >= 0) {
            slots.get(empty).set(stack.copyWithCount(1));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot instanceof RecordSlot) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof ShopRuntimeHost
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D, true);
    }

    /** Shows a recorded item; vanilla slot logic can never place into or take from it. */
    private static final class RecordSlot extends Slot {
        private RecordSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
