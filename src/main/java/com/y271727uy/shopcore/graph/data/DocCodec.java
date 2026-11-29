package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Reads and writes one kind of doc as a {@link CompoundTag}. Used by {@link DocSlot} and {@link DocList}:
 * {@link #plain} for a single doc class, {@link DocTypes} for a family of doc classes told apart by a type id.
 */
public interface DocCodec<T extends IPersistedSerializable> {
    CompoundTag write(T doc);

    /** The doc stored in {@code tag}, or {@code null} when it cannot be read (an unknown type id). */
    @Nullable
    T read(CompoundTag tag);

    /** Codec for a single doc class: the tag is the doc's own {@code @Persisted} fields. */
    static <T extends IPersistedSerializable> DocCodec<T> plain(Supplier<T> factory) {
        Objects.requireNonNull(factory, "factory");
        return new DocCodec<>() {
            @Override
            public CompoundTag write(T doc) {
                return doc.serializeNBT();
            }

            @Override
            public T read(CompoundTag tag) {
                T doc = factory.get();
                doc.deserializeNBT(tag);
                return doc;
            }
        };
    }
}
