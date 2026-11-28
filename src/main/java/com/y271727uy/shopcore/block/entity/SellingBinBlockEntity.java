package com.y271727uy.shopcore.block.entity;

import com.y271727uy.shopcore.all.ModBlockEntities;
import com.y271727uy.shopcore.all.ModMenus;
import com.y271727uy.shopcore.block.SellingBinBlock;
import com.y271727uy.shopcore.api.economic.currency.ShopcoreCurrency;
import com.y271727uy.shopcore.client.menu.SellingBinMenu;
import com.y271727uy.shopcore.api.economic.currency.CurrencyDenomination;
import com.y271727uy.shopcore.api.economic.currency.CurrencyOperationResult;
import com.y271727uy.shopcore.api.economic.tax.ShopcoreTax;
import com.y271727uy.shopcore.api.economic.tax.TaxQuote;
import com.y271727uy.shopcore.api.gameplay.sellingbin.event.SellingBinSoldEvent;
import com.y271727uy.shopcore.event.SellingBinEvents;
import com.y271727uy.shopcore.gameplay.sellingbin.SellingBinGroupManager;
import com.y271727uy.shopcore.recipe.SellingBinRecipe;
import com.y271727uy.shopcore.recipe.SellingBinRecipeLookup;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SellingBinBlockEntity extends BlockEntity implements MenuProvider {

    /**
     * 默认结算间隔：12000 tick（10 分钟）执行一次配方，具体等级的间隔见 {@link #getIntervalTicks(BlockState)}。
     * <p>
     * Default settlement interval: 12000 ticks (10 minutes); per-tier intervals come from
     * {@link #getIntervalTicks(BlockState)}.
     */
    public static final int INTERVAL_TICKS = 10 * 60 * 20;
    private static final float LID_ANIMATION_STEP = 0.1F;

    /**
     * 倒计时：距离下次执行还剩多少 tick。
     * <p>
     * Countdown: ticks remaining until the next settlement run.
     * <p>
     * 已知问题 / Known issue：倒计时期间每 tick 都会调用 {@link #setChanged()}，详见 {@link #tick}。
     * {@link #setChanged()} is called on every countdown tick; see {@link #tick}.
     */
    private int ticksUntilRun = INTERVAL_TICKS;
    private boolean lidTargetOpen = false;
    private float lastLidOpenProgress = 0.0F;
    private float lidOpenProgress = 0.0F;
    private boolean suppressInventorySync = false;
    @Nullable
    private UUID boundPlayerUuid;
    @Nullable
    private String boundPlayerName;
    private boolean boundTaxExempt;
    private boolean transactionNotificationEnabled;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> ticksUntilRun;
                case 1 -> getIntervalTicks(getBlockState());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                ticksUntilRun = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    /**
     * 简单测试用物品槽位。之后你可以改成：把物品“卖出”并给玩家奖励。
     */
    public final ItemStackHandler itemHandler = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (!suppressInventorySync && level != null && !level.isClientSide) {
                syncClientState(worldPosition, getBlockState());
            }
        }
    };

    public final LazyOptional<IItemHandler> handlerOptional = LazyOptional.of(() -> itemHandler);

    // Registry of loaded server-side SellingBinBlockEntity instances for debugging/commands
    private static final java.util.Set<SellingBinBlockEntity> LOADED_INSTANCES = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            LOADED_INSTANCES.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED_INSTANCES.remove(this);
    }

    /**
     * Return a snapshot of currently loaded SellingBinBlockEntity instances on the server.
     */
    public static java.util.Collection<SellingBinBlockEntity> getLoadedInstances() {
        return java.util.List.copyOf(LOADED_INSTANCES);
    }

    public SellingBinBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SELLING_BIN.get(), pos, state);
    }

    public SellingBinBlockEntity(BlockEntityType<? extends SellingBinBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        ticksUntilRun = getIntervalTicks(state);
    }

    private static int getIntervalTicks(BlockState state) {
        return state.getBlock() instanceof SellingBinBlock sellingBin
                ? sellingBin.getIntervalTicks()
                : INTERVAL_TICKS;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        handlerOptional.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return handlerOptional.cast();
        }
        return super.getCapability(cap, side);
    }

    public void setLidTargetOpen(boolean open) {
        if (this.lidTargetOpen == open) {
            return;
        }

        this.lidTargetOpen = open;
        playLidSound(open);
        syncClientState(worldPosition, getBlockState());
    }

    private void playLidSound(boolean open) {
        if (level == null || level.isClientSide) {
            return;
        }

        level.playSound(
                null,
                worldPosition,
                open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE,
                SoundSource.BLOCKS,
                0.5F,
                level.random.nextFloat() * 0.1F + 0.9F
        );
    }

    private void syncClientState(BlockPos pos, BlockState state) {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public boolean isBound() {
        return boundPlayerUuid != null;
    }

    public boolean isBoundTo(Player player) {
        return isBoundTo(player.getUUID());
    }

    public boolean isBoundTo(UUID playerUuid) {
        return playerUuid.equals(boundPlayerUuid);
    }

    public boolean isTaxExempt() {
        return boundTaxExempt;
    }

    @SuppressWarnings("unused")
    public boolean isTransactionNotificationEnabled() {
        return transactionNotificationEnabled;
    }

    public boolean toggleTransactionNotification() {
        transactionNotificationEnabled = !transactionNotificationEnabled;
        syncClientState(worldPosition, getBlockState());
        return transactionNotificationEnabled;
    }

    @Nullable
    @SuppressWarnings("unused")
    public UUID getBoundPlayerUuid() {
        return boundPlayerUuid;
    }

    @Nullable
    public String getBoundPlayerName() {
        return boundPlayerName;
    }

    public boolean bindTo(Player player, boolean taxExempt) {
        UUID playerUuid = player.getUUID();
        if (boundPlayerUuid != null && !boundPlayerUuid.equals(playerUuid)) {
            return false;
        }

        boundPlayerUuid = playerUuid;
        boundPlayerName = player.getScoreboardName();
        boundTaxExempt = taxExempt;
        syncClientState(worldPosition, getBlockState());
        return true;
    }

    public boolean unbind(Player player) {
        if (!isBoundTo(player)) {
            return false;
        }

        boundPlayerUuid = null;
        boundPlayerName = null;
        boundTaxExempt = false;
        syncClientState(worldPosition, getBlockState());
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", itemHandler.serializeNBT());
        tag.putInt("TicksUntilRun", ticksUntilRun);
        if (boundPlayerUuid != null) {
            tag.putUUID("BoundPlayerUuid", boundPlayerUuid);
        }
        if (boundPlayerName != null) {
            tag.putString("BoundPlayerName", boundPlayerName);
        }
        tag.putBoolean("BoundTaxExempt", boundTaxExempt);
        tag.putBoolean("TransactionNotificationEnabled", transactionNotificationEnabled);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        tag.put("Inventory", itemHandler.serializeNBT());
        tag.putInt("TicksUntilRun", ticksUntilRun);
        tag.putBoolean("LidTargetOpen", lidTargetOpen);
        tag.putFloat("LidOpenProgress", lidOpenProgress);
        tag.putFloat("LastLidOpenProgress", lastLidOpenProgress);
        if (boundPlayerUuid != null) {
            tag.putUUID("BoundPlayerUuid", boundPlayerUuid);
        }
        if (boundPlayerName != null) {
            tag.putString("BoundPlayerName", boundPlayerName);
        }
        tag.putBoolean("BoundTaxExempt", boundTaxExempt);
        tag.putBoolean("TransactionNotificationEnabled", transactionNotificationEnabled);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        readInventoryTag(tag);
        ticksUntilRun = tag.contains("TicksUntilRun") ? tag.getInt("TicksUntilRun") : getIntervalTicks(getBlockState());
        this.lidTargetOpen = tag.getBoolean("LidTargetOpen");
        this.lidOpenProgress = tag.getFloat("LidOpenProgress");
        this.lastLidOpenProgress = tag.getFloat("LastLidOpenProgress");
        this.boundPlayerUuid = tag.hasUUID("BoundPlayerUuid") ? tag.getUUID("BoundPlayerUuid") : null;
        this.boundPlayerName = tag.contains("BoundPlayerName") ? tag.getString("BoundPlayerName") : null;
        this.boundTaxExempt = tag.getBoolean("BoundTaxExempt");
        this.transactionNotificationEnabled = tag.getBoolean("TransactionNotificationEnabled");
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        suppressInventorySync = true;
        try {
            readInventoryTag(tag);
        } finally {
            suppressInventorySync = false;
        }
        ticksUntilRun = tag.contains("TicksUntilRun") ? tag.getInt("TicksUntilRun") : getIntervalTicks(getBlockState());
        this.boundPlayerUuid = tag.hasUUID("BoundPlayerUuid") ? tag.getUUID("BoundPlayerUuid") : null;
        this.boundPlayerName = tag.contains("BoundPlayerName") ? tag.getString("BoundPlayerName") : null;
        this.boundTaxExempt = tag.getBoolean("BoundTaxExempt");
        this.transactionNotificationEnabled = tag.getBoolean("TransactionNotificationEnabled");
    }

    private void readInventoryTag(CompoundTag tag) {
        if (!tag.contains("Inventory")) {
            return;
        }

        // Backward compat: older worlds may have saved only 9 slots.
        // ItemStackHandler NBT format uses {"Size":N, "Items":[{Slot:..}, ...]}
        CompoundTag inv = tag.getCompound("Inventory");
        int savedSize = inv.contains("Size") ? inv.getInt("Size") : itemHandler.getSlots();
        if (savedSize < itemHandler.getSlots()) {
            // Read the old inventory into a temporary handler and copy into our 27-slot handler.
            ItemStackHandler old = new ItemStackHandler(savedSize);
            old.deserializeNBT(inv);
            for (int i = 0; i < Math.min(savedSize, itemHandler.getSlots()); i++) {
                itemHandler.setStackInSlot(i, old.getStackInSlot(i));
            }
        } else {
            itemHandler.deserializeNBT(inv);
        }
    }

    public void dropInventory(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }

        suppressInventorySync = true;
        try {
            for (int i = 0; i < itemHandler.getSlots(); i++) {
                ItemStack stack = itemHandler.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }

                Block.popResource(level, pos, stack.copy());
                itemHandler.setStackInSlot(i, ItemStack.EMPTY);
            }
        } finally {
            suppressInventorySync = false;
        }
        setChanged();
    }

    /**
     * 每 tick 调用：推进开盖动画（双端），并在服务端推进结算倒计时，到点后执行一次 {@link #runAllRecipes(Level)}。
     * <p>
     * Called every tick: advances the lid animation (both sides) and, on the server, the settlement
     * countdown; runs {@link #runAllRecipes(Level)} once when it reaches zero.
     *
     * <h2>已知问题：倒计时期间每 tick 调用 setChanged()</h2>
     * 为了让 {@link #ticksUntilRun} 能随存档保存，倒计时未到时每 tick 都会调用 {@link #setChanged()}。
     * 原版的 {@code setChanged()} 除了把区块标记为未保存，还会调用
     * {@code Level#updateNeighbourForOutputSignal} 通知周围方块（供比较器使用），
     * 而出货箱并没有比较器输出。结果是：每个出货箱每 tick 都有一次无用的邻居更新，
     * 所在区块也始终处于未保存状态，每次自动保存都会重写。开销与出货箱数量成正比，即使箱子是空的。
     *
     * <h2>Known issue: setChanged() on every countdown tick</h2>
     * To persist {@link #ticksUntilRun}, {@link #setChanged()} is called on every tick while the
     * countdown is running. Vanilla {@code setChanged()} not only marks the chunk unsaved but also calls
     * {@code Level#updateNeighbourForOutputSignal} (for comparators), even though the selling bin has
     * no comparator output. Each bin therefore triggers a useless neighbour update every tick and keeps
     * its chunk permanently dirty, so every autosave rewrites it. The cost scales with the number of
     * bins, even when they are empty.
     *
     * <h2>修复时必须保持的行为（出货箱的正确性优先于性能）</h2>
     * <ul>
     *     <li>每个周期只结算一次。不允许因为区块重载、补算或时间跳跃而重复结算（会导致刷钱或重复扣物品）。</li>
     *     <li>当前语义：倒计时只在区块加载时推进，区块卸载即暂停。若改为基于游戏时间
     *         （如 {@code nextRunGameTime}），卸载期间时间也会流逝，这是行为变更，需要明确决定；
     *         即使改，重新加载后最多也只能结算一次，不能补算多轮。</li>
     *     <li>倒计时进度要能随存档保存；旧存档中的 {@code TicksUntilRun} 字段必须能被正确读取或换算。</li>
     *     <li>{@link #dataAccess} 第 0 项供 GUI 显示剩余 tick，修改后必须仍然返回剩余 tick 数。</li>
     *     <li>结算间隔取自 {@link #getIntervalTicks(BlockState)}，不同等级的出货箱间隔可能不同。</li>
     *     <li>结算后仍需 {@link #setChanged()}：库存和市场数据确实发生了变化。</li>
     *     <li>{@link #runAllRecipesBroadcast(Level)}（{@code /shopcore sellingbin sell}）目前不会重置倒计时，
     *         修改时保持一致或明确调整。</li>
     *     <li>开盖动画在双端运行，不能受倒计时改动影响。</li>
     * </ul>
     *
     * <h2>Behaviour that any fix must preserve (correctness over performance)</h2>
     * <ul>
     *     <li>Settle exactly once per interval. Chunk reloads, catch-up logic or time jumps must never
     *         cause repeated settlement (that would duplicate money or consume items twice).</li>
     *     <li>Current semantics: the countdown only advances while the chunk is loaded and pauses when it
     *         unloads. Switching to game time (e.g. {@code nextRunGameTime}) lets time pass while unloaded;
     *         that is a behaviour change and must be decided explicitly. Even then, at most one settlement
     *         may run after reload; no multi-round catch-up.</li>
     *     <li>Countdown progress must persist with the save, and the legacy {@code TicksUntilRun} tag in
     *         old saves must still load or be converted correctly.</li>
     *     <li>Index 0 of {@link #dataAccess} feeds the GUI's remaining-ticks display and must keep
     *         returning the remaining ticks.</li>
     *     <li>The interval comes from {@link #getIntervalTicks(BlockState)} and may differ per bin tier.</li>
     *     <li>{@link #setChanged()} is still required after a settlement, since inventory and market data
     *         really changed.</li>
     *     <li>{@link #runAllRecipesBroadcast(Level)} ({@code /shopcore sellingbin sell}) currently does not
     *         reset the countdown; keep that consistent or change it deliberately.</li>
     *     <li>The lid animation runs on both sides and must not be affected by countdown changes.</li>
     * </ul>
     */
    @SuppressWarnings("unused")
    public void tick(Level level, BlockPos pos, BlockState state) {

        float targetProgress = lidTargetOpen ? 1.0F : 0.0F;
        this.lastLidOpenProgress = lidOpenProgress;
        if (lidOpenProgress != targetProgress) {
            if (lidOpenProgress < targetProgress) {
                lidOpenProgress = Math.min(targetProgress, lidOpenProgress + LID_ANIMATION_STEP);
            } else {
                lidOpenProgress = Math.max(targetProgress, lidOpenProgress - LID_ANIMATION_STEP);
            }
        }
        if (level.isClientSide) return;
        if (--ticksUntilRun > 0) {
            setChanged();
            return;
        }

        ticksUntilRun = getIntervalTicks(state);
        runAllRecipes(level);
        setChanged();
    }

    public float getLidOpenProgress(float partialTick) {
        float targetProgress = lidTargetOpen ? 1.0F : 0.0F;
        if (lidOpenProgress == targetProgress) {
            return targetProgress;
        }
        if (partialTick == 1) {
            return lidOpenProgress;
        }
        float original = Mth.lerp(partialTick, lastLidOpenProgress, lidOpenProgress);

        return original < 0.5f
            ? 4 * original * original * original
            : (float) (1 - Math.pow(-2 * original + 2, 3) / 2);
    }

    public void runAllRecipesBroadcast(Level level) {
        if (level.isClientSide) {
            return;
        }
        runAllRecipes(level, true);
    }

    private void runAllRecipes(Level level) {
        runAllRecipes(level, false);
    }

    private void runAllRecipes(Level level, boolean forceSync) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        int slots = itemHandler.getSlots();

        // Snapshot inputs first so outputs inserted during this tick won't affect which slots are processed.
        record Planned(int slot, SellingBinRecipe recipe, int sellCount) {}
        List<Planned> planned = new ArrayList<>();
        boolean marketChanged = false;

        for (int slot = 0; slot < slots; slot++) {
            var stack = itemHandler.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            var recipeOpt = SellingBinRecipeLookup.find(level, stack);
            if (recipeOpt.isEmpty()) continue;

            SellingBinRecipe recipe = recipeOpt.get();
            int inputCount = Math.max(1, recipe.getInputCount());
            int sellCount = stack.getCount() / inputCount;
            if (sellCount <= 0) continue;

            planned.add(new Planned(slot, recipe, sellCount));
        }

        // Keep per-slot dirty marking, but sync the completed inventory only once.
        boolean wasInventorySyncSuppressed = suppressInventorySync;
        boolean inventoryChanged = false;
        suppressInventorySync = true;
        try {
            // Execute all planned operations.
            for (Planned p : planned) {
                // Re-check slot still has an item and can consume 1.
                var current = itemHandler.getStackInSlot(p.slot());
                if (current.isEmpty()) continue;
                ItemStack soldStack = current.copy();

                int available = current.getCount();
                int toSell = Math.min(p.sellCount(), available);
                if (toSell <= 0) continue;

                int inputCount = Math.max(1, p.recipe().getInputCount());
                int requiredItems = toSell * inputCount;
                if (requiredItems <= 0 || available < requiredItems) {
                    continue;
                }

                // produce outputs: each recipe batch triggers one roll (base/max) and totals are accumulated
                int totalOut = 0;
                for (int k = 0; k < toSell; k++) {
                    totalOut += p.recipe().rollOutputCount(level, current);
                }
                if (totalOut <= 0) continue;

                var out = p.recipe().output.copy();
                out.setCount(totalOut);

                if (boundPlayerUuid != null) {
                    TaxQuote tax = depositBoundRevenue(level, out);
                    if (tax == null) {
                        continue;
                    }

                    inventoryChanged = true;
                    itemHandler.extractItem(p.slot(), requiredItems, false);
                    marketChanged |= SellingBinGroupManager.recordSale(serverLevel, p.recipe(), soldStack, toSell);
                    postSold(serverLevel, p.recipe(), soldStack, requiredItems, toSell, out, boundPlayerUuid, tax);
                    continue;
                }

                // consume all chosen inputs
                inventoryChanged = true;
                itemHandler.extractItem(p.slot(), requiredItems, false);
                marketChanged |= SellingBinGroupManager.recordSale(serverLevel, p.recipe(), soldStack, toSell);
                postSold(serverLevel, p.recipe(), soldStack, requiredItems, toSell, out, null, null);

                var remaining = out;
                for (int i = 0; i < slots; i++) {
                    remaining = itemHandler.insertItem(i, remaining, false);
                    if (remaining.isEmpty()) break;
                }

                if (!remaining.isEmpty()) {
                    net.minecraft.world.level.block.Block.popResource(level, worldPosition, remaining);
                }
            }
        } finally {
            suppressInventorySync = wasInventorySyncSuppressed;
            if (!suppressInventorySync && (inventoryChanged || forceSync)) {
                syncClientState(worldPosition, getBlockState());
            }
        }

        if (marketChanged) {
            SellingBinEvents.syncAllPlayers(serverLevel);
        }
    }

    private void postSold(ServerLevel level, SellingBinRecipe recipe, ItemStack soldStack, int consumed, int batches,
                          ItemStack output, @Nullable UUID account, @Nullable TaxQuote tax) {
        ItemStack sold = soldStack.copy();
        sold.setCount(consumed);
        MinecraftForge.EVENT_BUS.post(new SellingBinSoldEvent(level, worldPosition, recipe.getId(), sold, batches,
                output, account, tax));
    }

    /** Deposits the output's value to the bound account; the tax withheld, or {@code null} if nothing was paid. */
    @Nullable
    private TaxQuote depositBoundRevenue(Level level, ItemStack outputStack) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return null;
        }
        if (boundPlayerUuid == null) {
            return null;
        }

        var denomination = CurrencyDenomination.fromItemStack(outputStack);
        if (denomination.isEmpty()) {
            return null;
        }

        long grossAmount = denomination.get().totalValue(outputStack.getCount());
        if (grossAmount <= 0L) {
            return null;
        }

        TaxQuote taxResult = ShopcoreTax.calculate(grossAmount, boundTaxExempt);
        long netAmount = taxResult.netAmount();
        if (netAmount <= 0L) {
            return null;
        }

        Player onlinePlayer = serverLevel.getServer().getPlayerList().getPlayer(boundPlayerUuid);
        CurrencyOperationResult result = onlinePlayer != null
                ? ShopcoreCurrency.increase(onlinePlayer, (double) netAmount)
                : ShopcoreCurrency.increase(boundPlayerUuid, (double) netAmount);

        boolean success = result.success();
        if (!success && onlinePlayer != null) {
            success = ShopcoreCurrency.increase(boundPlayerUuid, (double) netAmount).success();
        }

        if (success && transactionNotificationEnabled && onlinePlayer instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    Component.translatable(
                            "message.shopcore.selling_bin.revenue_notice",
                            Component.literal(Long.toString(netAmount))
                                    .withStyle(net.minecraft.ChatFormatting.GOLD)
                    ).withStyle(net.minecraft.ChatFormatting.GREEN),
                    false
            );
        }

        return success ? taxResult : null;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.shopcore.selling_bin");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SellingBinMenu(ModMenus.SELLING_BIN.get(), containerId, playerInventory, this, dataAccess);
    }
}

