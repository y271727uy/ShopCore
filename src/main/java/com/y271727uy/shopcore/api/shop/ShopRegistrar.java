package com.y271727uy.shopcore.api.shop;

import com.y271727uy.shopcore.core.shop.daily.ShopDailyItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Registers complete shops from their {@link ShopDefinition}: one call gives the shop block, its block item, its
 * block entity type and its daily report item ({@code <name>_daily}). No block, block entity or item class has to
 * be written.
 * <pre>{@code
 * private static final ShopRegistrar SHOPS = new ShopRegistrar(MODID);
 * public static final RegisteredShop COUNTER = SHOPS.shop("my_counter",
 *         ShopPresets.linearQueue(SHOP_ID, ACCEPTED).withOpeningHours(OpeningHours.NIGHT));
 * // in the mod constructor:
 * SHOPS.register(modBus);
 * }</pre>
 * The definition is built when the field initializes, so prices declared by its {@code AcceptedItems} are in
 * place before the price system bootstraps. For custom block behavior pass a {@link ShopBlockFactory} that
 * creates a subclass of {@link RegisteredShopBlock}.
 * <p>
 * The daily report uses ShopCore's shared template and item model; the shop's block still needs its own
 * blockstate, block/item models, loot table and name translation.
 */
public final class ShopRegistrar {
    private static final List<RegisteredShop> ALL = new ArrayList<>();

    private final String modId;
    private final DeferredRegister<Block> blocks;
    private final DeferredRegister<Item> items;
    private final DeferredRegister<BlockEntityType<?>> blockEntityTypes;
    private final List<RegisteredShop> shops = new ArrayList<>();

    public ShopRegistrar(String modId) {
        this.modId = Objects.requireNonNull(modId, "modId");
        blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
        items = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
        blockEntityTypes = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, modId);
    }

    /** A shop with a wooden block (oak plank properties) and the standard counter interaction. */
    public RegisteredShop shop(String name, ShopDefinition definition) {
        return shop(name, definition, () -> BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS));
    }

    /** A shop with the given block properties and the standard counter interaction. */
    public RegisteredShop shop(String name, ShopDefinition definition, Supplier<BlockBehaviour.Properties> properties) {
        return shop(name, definition, properties, RegisteredShopBlock::new);
    }

    /** A shop whose block is created by {@code blockFactory}, e.g. a {@link RegisteredShopBlock} subclass. */
    public RegisteredShop shop(String name, ShopDefinition definition, Supplier<BlockBehaviour.Properties> properties,
                               ShopBlockFactory blockFactory) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(definition, "definition");
        Objects.requireNonNull(properties, "properties");
        Objects.requireNonNull(blockFactory, "blockFactory");
        RegisteredShop shop = new RegisteredShop(definition);
        shop.block = blocks.register(name,
                () -> Objects.requireNonNull(blockFactory.create(properties.get(), shop::newBlockEntity), "block"));
        shop.item = items.register(name, () -> new BlockItem(shop.block.get(), new Item.Properties()));
        shop.daily = items.register(name + "_daily",
                () -> new ShopDailyItem(new Item.Properties().stacksTo(1), definition.id(), definition::displayName));
        shop.blockEntityType = blockEntityTypes.register(name,
                () -> BlockEntityType.Builder.<ShopBlockEntity>of(shop::newBlockEntity, shop.block.get()).build(null));
        shops.add(shop);
        ShopCatalog.add(new ShopCatalog.Entry(ResourceLocation.fromNamespaceAndPath(modId, name), definition,
                ShopCatalog.Origin.JAVA, modId, shop.block));
        synchronized (ALL) {
            ALL.add(shop);
        }
        return shop;
    }

    /** The mod id these shops are registered under. */
    public String modId() {
        return modId;
    }

    /** The shops registered here, in registration order. */
    public List<RegisteredShop> shops() {
        return List.copyOf(shops);
    }

    /** Every shop registered by any registrar, in registration order; e.g. to fill a creative tab. */
    public static List<RegisteredShop> allShops() {
        synchronized (ALL) {
            return List.copyOf(ALL);
        }
    }

    /** Attaches every shop registered here to the mod event bus; call once from the mod constructor. */
    public void register(IEventBus modBus) {
        blocks.register(modBus);
        items.register(modBus);
        blockEntityTypes.register(modBus);
    }
}
