package com.y271727uy.shopcore.graph.data.shop;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** The block sound types a shop block can use: the ones KubeJS block builders offer shortcuts for. */
public enum BlockSound {
    WOOD, STONE, GRAVEL, GRASS, SAND, CROP, GLASS, NONE;

    /** The id stored in {@link BlockDoc#sound}. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Nullable
    public static BlockSound byId(String id) {
        for (BlockSound sound : values()) {
            if (sound.id().equals(id)) return sound;
        }
        return null;
    }
}
