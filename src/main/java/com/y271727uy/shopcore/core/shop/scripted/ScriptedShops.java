package com.y271727uy.shopcore.core.shop.scripted;

import com.google.gson.JsonObject;
import com.y271727uy.shopcore.api.shop.DefinedShopBlockEntity;
import com.y271727uy.shopcore.api.shop.ShopBlockEntity;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.shop.daily.ShopDailyItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Shops declared by scripts that run during registration (the CraftTweaker {@code #loader shopcore} scripts).
 * Independent of any script mod: a declaration is plain data, registered here into the block, item and block
 * entity registries, shown in ShopCore's creative tab, and given generated client assets.
 */
public final class ScriptedShops {
    /** The model a scripted shop uses unless the script picks another. */
    public static final ResourceLocation DEFAULT_MODEL = ResourceLocation.fromNamespaceAndPath("shopcore", "block/test_shop");

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private ScriptedShops() {
    }

    /** Declares a shop; registered at the next block / item / block entity registry events. */
    public static synchronized Entry declare(ResourceLocation id, ShopDefinition definition, Component name,
                                             ResourceLocation model, float hardness) {
        return declare(id, definition, name, model, null, hardness, SoundType.WOOD);
    }

    /**
     * Declares a shop with every block setting.
     *
     * @param texture when set, the block is a full cube with this texture on all faces and {@code model} is unused
     */
    public static synchronized Entry declare(ResourceLocation id, ShopDefinition definition, Component name,
                                             ResourceLocation model, @Nullable ResourceLocation texture,
                                             float hardness, SoundType sound) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(sound, "sound");
        for (Entry entry : ENTRIES) {
            if (entry.id.equals(id)) {
                throw new IllegalArgumentException("Shop " + id + " is declared twice");
            }
        }
        Entry entry = new Entry(id, definition, name, model, texture, hardness, sound);
        ENTRIES.add(entry);
        ShopCatalog.add(new ShopCatalog.Entry(id, definition, ShopCatalog.Origin.CRAFTTWEAKER, "crafttweaker",
                () -> entry.block));
        return entry;
    }

    public static synchronized List<Entry> all() {
        return List.copyOf(ENTRIES);
    }

    public static void registerBlocks(RegisterEvent.RegisterHelper<Block> helper) {
        for (Entry entry : all()) {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                    .strength(entry.hardness).sound(entry.sound).noOcclusion();
            entry.block = new ScriptedShopBlock(properties, entry::newBlockEntity, entry::shopName);
            helper.register(entry.id, entry.block);
        }
    }

    public static void registerItems(RegisterEvent.RegisterHelper<Item> helper) {
        for (Entry entry : all()) {
            entry.item = new ScriptedShopBlockItem(entry.block, new Item.Properties());
            helper.register(entry.id, entry.item);
            entry.daily = new ShopDailyItem(new Item.Properties().stacksTo(1), entry.definition.id(), entry::shopName);
            helper.register(entry.id.withSuffix("_daily"), entry.daily);
        }
    }

    public static void registerBlockEntityTypes(RegisterEvent.RegisterHelper<BlockEntityType<?>> helper) {
        for (Entry entry : all()) {
            entry.type = BlockEntityType.Builder.<ShopBlockEntity>of(entry::newBlockEntity, entry.block).build(null);
            helper.register(entry.id, entry.type);
        }
    }

    /**
     * Writes each shop's blockstate (its model, turned with the shop's facing) and item model below
     * {@code assetsRoot} ({@code assets/<namespace>/...}), for the generated client resource pack.
     */
    public static void writeClientAssets(Path assetsRoot) throws IOException {
        for (Entry entry : all()) {
            String model = entry.model.toString();
            if (entry.texture != null) {
                // A textured shop is a plain cube: generate its block model.
                model = entry.id.getNamespace() + ":block/" + entry.id.getPath();
                JsonObject textures = new JsonObject();
                textures.addProperty("all", entry.texture.toString());
                JsonObject cube = new JsonObject();
                cube.addProperty("parent", "minecraft:block/cube_all");
                cube.add("textures", textures);
                write(assetsRoot.resolve(entry.id.getNamespace()).resolve("models").resolve("block")
                        .resolve(entry.id.getPath() + ".json"), cube.toString());
            }
            JsonObject variants = new JsonObject();
            String[] facings = {"north", "east", "south", "west"};
            for (int i = 0; i < facings.length; i++) {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", model);
                if (i > 0) {
                    variant.addProperty("y", i * 90);
                }
                variants.add("facing=" + facings[i], variant);
            }
            JsonObject blockstate = new JsonObject();
            blockstate.add("variants", variants);
            write(assetsRoot.resolve(entry.id.getNamespace()).resolve("blockstates")
                    .resolve(entry.id.getPath() + ".json"), blockstate.toString());

            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", model);
            write(assetsRoot.resolve(entry.id.getNamespace()).resolve("models").resolve("item")
                    .resolve(entry.id.getPath() + ".json"), itemModel.toString());
        }
    }

    private static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    /** One declared shop and, once registered, its objects. */
    public static final class Entry {
        private final ResourceLocation id;
        private final ShopDefinition definition;
        private final Component name;
        private final ResourceLocation model;
        @Nullable
        private final ResourceLocation texture;
        private final float hardness;
        private final SoundType sound;
        private Block block;
        private Item item;
        private Item daily;
        private BlockEntityType<ShopBlockEntity> type;

        private Entry(ResourceLocation id, ShopDefinition definition, Component name, ResourceLocation model,
                      @Nullable ResourceLocation texture, float hardness, SoundType sound) {
            this.id = id;
            this.definition = Objects.requireNonNull(definition, "definition");
            this.name = name;
            this.model = Objects.requireNonNull(model, "model");
            this.texture = texture;
            this.hardness = hardness;
            this.sound = sound;
        }

        public ResourceLocation id() {
            return id;
        }

        public ShopDefinition definition() {
            return definition;
        }

        /** The texture of a textured (full cube) shop, or {@code null} for one with a model. */
        @Nullable
        public ResourceLocation texture() {
            return texture;
        }

        /** The script's name, or the definition's translated name. */
        public Component shopName() {
            return name != null ? name.copy() : definition.displayName();
        }

        /** The block item, once items are registered. */
        public Item item() {
            return item;
        }

        /** The daily report item, once items are registered. */
        public Item daily() {
            return daily;
        }

        ShopBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new DefinedShopBlockEntity(type, pos, state, definition);
        }
    }
}
