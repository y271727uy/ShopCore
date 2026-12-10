package com.y271727uy.shopcore.graph.importer;

import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShops;
import com.y271727uy.shopcore.graph.data.shop.BlockSound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

import java.util.Map;

/** What a registered block tells about itself, for {@link ShopDefinitionReader.BlockFacts}. */
public final class BlockFactsReader {
    private static final Map<SoundType, BlockSound> SOUNDS = Map.of(
            SoundType.WOOD, BlockSound.WOOD,
            SoundType.STONE, BlockSound.STONE,
            SoundType.GRAVEL, BlockSound.GRAVEL,
            SoundType.GRASS, BlockSound.GRASS,
            SoundType.SAND, BlockSound.SAND,
            SoundType.CROP, BlockSound.CROP,
            SoundType.GLASS, BlockSound.GLASS,
            SoundType.EMPTY, BlockSound.NONE);

    private BlockFactsReader() {
    }

    /** The block's translated name, hardness and sound (other sounds become wood); the texture is unknown. */
    public static ShopDefinitionReader.BlockFacts of(Block block) {
        return of(block, "");
    }

    /**
     * The facts of a registered shop's block. CraftTweaker shops keep their texture, so theirs is known; blocks do not
     * keep one otherwise.
     */
    public static ShopDefinitionReader.BlockFacts of(ShopCatalog.Entry shop) {
        String texture = "";
        if (shop.origin() == ShopCatalog.Origin.CRAFTTWEAKER) {
            for (ScriptedShops.Entry scripted : ScriptedShops.all()) {
                ResourceLocation scriptedTexture = scripted.texture();
                if (scripted.id().equals(shop.blockId()) && scriptedTexture != null) texture = scriptedTexture.toString();
            }
        }
        return of(shop.block().get(), texture);
    }

    private static ShopDefinitionReader.BlockFacts of(Block block, String texture) {
        BlockSound sound = SOUNDS.getOrDefault(block.defaultBlockState().getSoundType(), BlockSound.WOOD);
        return new ShopDefinitionReader.BlockFacts(block.getName().getString(), texture, block.defaultDestroyTime(),
                sound.id());
    }
}
