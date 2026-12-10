package com.y271727uy.shopcore.integration.kubejs.block;

import com.y271727uy.shopcore.api.shop.DefinedShopBlockEntity;
import com.y271727uy.shopcore.api.shop.RegisteredShopBlock;
import com.y271727uy.shopcore.api.shop.ShopBlockEntity;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import dev.latvian.mods.kubejs.block.BlockBuilder;
import dev.latvian.mods.kubejs.client.LangEventJS;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The {@code shopcore:shop} block type: a complete shop from a startup script, the KubeJS counterpart of
 * {@code ShopRegistrar}. Everything a KubeJS block offers (textures, model, hardness, sound, loot, item) works as
 * usual; {@link #shop} gives it the shop.
 * <pre>{@code
 * StartupEvents.registry('block', e => {
 *   e.create('fruit_stall', 'shopcore:shop')
 *     .displayName('Fruit Stall')
 *     .shop(ShopPresets.linearQueue('kubejs:fruit_stall',
 *         AcceptedItems.priced().add('minecraft:apple', 4).build()).withOpeningHours(OpeningHours.DAY))
 * })
 * }</pre>
 * Alongside the block, ShopCore registers its block entity type (same id) and its daily report item
 * ({@code <id>_daily}, shared template and model). A display name also becomes the shop's name
 * ({@code ShopDefinition#displayName()}), used by the daily report.
 */
public class ShopBlockBuilder extends BlockBuilder {
    public static final String TYPE = "shopcore:shop";

    public transient ShopDefinition definition;
    private transient ShopBlockEntityTypeBuilder blockEntityType;

    public ShopBlockBuilder(ResourceLocation id) {
        super(id);
    }

    /** The shop this block hosts; required. */
    public ShopBlockBuilder shop(ShopDefinition definition) {
        this.definition = definition;
        return this;
    }

    private ShopDefinition requireDefinition() {
        if (definition == null) {
            throw new IllegalStateException("Shop block " + id + " needs .shop(definition)");
        }
        return definition;
    }

    @Override
    public Block createObject() {
        requireDefinition();
        return new RegisteredShopBlock(createProperties(), this::newBlockEntity);
    }

    ShopBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DefinedShopBlockEntity(blockEntityType.get(), pos, state, definition);
    }

    @Override
    public void createAdditionalObjects() {
        super.createAdditionalObjects();
        ShopDefinition shop = requireDefinition();
        ShopCatalog.add(new ShopCatalog.Entry(id, shop, ShopCatalog.Origin.KUBEJS, "kubejs", this));
        blockEntityType = new ShopBlockEntityTypeBuilder(id, this);
        RegistryInfo.BLOCK_ENTITY_TYPE.addBuilder(blockEntityType);
        RegistryInfo.ITEM.addBuilder(new ShopDailyItemBuilder(newID("", "_daily"), shop));
    }

    @Override
    public void generateLang(LangEventJS lang) {
        super.generateLang(lang);
        if (definition != null && displayName != null) {
            lang.add(id.getNamespace(), definition.displayNameKey(), displayName.getString());
        }
    }
}
