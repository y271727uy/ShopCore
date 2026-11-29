package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.ITagSerializable;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A field holding one doc of a family (for example "the shop's queue": linear or counter), or nothing.
 * <p>
 * Declare it {@code final} with {@code @Persisted(subPersisted = true)}: LDLib then saves it through
 * {@link #serializeNBT()} and loads it in place through {@link #deserializeNBT}. A stored doc whose type is not
 * known (written by a newer ShopCore, or by an addon that is missing) is kept as raw data and written back
 * unchanged, so opening and saving a file never drops it.
 */
public final class DocSlot<T extends IPersistedSerializable> implements ITagSerializable<CompoundTag> {
    private final DocCodec<T> codec;
    @Nullable
    private T value;
    @Nullable
    private CompoundTag unreadable;

    public DocSlot(DocCodec<T> codec) {
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    public DocSlot(DocCodec<T> codec, @Nullable T initial) {
        this(codec);
        this.value = initial;
    }

    @Nullable
    public T get() {
        return value;
    }

    public void set(@Nullable T value) {
        this.value = value;
        this.unreadable = null;
    }

    public boolean isEmpty() {
        return value == null;
    }

    /** Whether the stored doc could not be read (unknown type); it is kept and saved back as is. */
    public boolean hasUnreadable() {
        return unreadable != null;
    }

    @Override
    public CompoundTag serializeNBT() {
        if (value != null) return codec.write(value);
        return unreadable == null ? new CompoundTag() : unreadable.copy();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        value = null;
        unreadable = null;
        if (tag.isEmpty()) return;
        value = codec.read(tag);
        if (value == null) unreadable = tag.copy();
    }
}
