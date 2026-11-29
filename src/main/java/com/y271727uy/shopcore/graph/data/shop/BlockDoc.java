package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/** The shop block's look and feel. */
public class BlockDoc implements IPersistedSerializable {
    /** Block name, also the shop's display name (daily report title). Empty: derived from the id. */
    @Persisted
    public String displayName = "";
    /** Texture for all faces, for example {@code minecraft:block/barrel_side}. Empty: the default shop texture. */
    @Persisted
    public String texture = "";
    @Persisted
    public float hardness = 2.0F;
    /** Sound type name: {@code wood}, {@code stone}, {@code metal}, ... */
    @Persisted
    public String sound = "wood";
}
