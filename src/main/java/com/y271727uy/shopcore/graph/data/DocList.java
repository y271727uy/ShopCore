package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.ITagSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * An ordered list of docs, usable as a normal {@link List}. Order is kept as stored (menu entries are written to
 * scripts in this order).
 * <p>
 * Declare it {@code final} with {@code @Persisted(subPersisted = true)}, like {@link DocSlot}. Entries of unknown
 * type are kept as raw data and written back after the readable ones.
 */
public final class DocList<T extends IPersistedSerializable> extends AbstractList<T> implements ITagSerializable<ListTag> {
    private final DocCodec<T> codec;
    private final List<T> docs = new ArrayList<>();
    private final List<CompoundTag> unreadable = new ArrayList<>();

    public DocList(DocCodec<T> codec) {
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    /** A list of one doc class. */
    public static <T extends IPersistedSerializable> DocList<T> of(Supplier<T> factory) {
        return new DocList<>(DocCodec.plain(factory));
    }

    /** A list mixing the doc classes of {@code types}. */
    public static <T extends IPersistedSerializable> DocList<T> typed(DocTypes<T> types) {
        return new DocList<>(types);
    }

    @Override
    public T get(int index) {
        return docs.get(index);
    }

    @Override
    public int size() {
        return docs.size();
    }

    @Override
    public T set(int index, T doc) {
        return docs.set(index, Objects.requireNonNull(doc, "doc"));
    }

    @Override
    public void add(int index, T doc) {
        docs.add(index, Objects.requireNonNull(doc, "doc"));
    }

    @Override
    public T remove(int index) {
        return docs.remove(index);
    }

    /** Number of stored entries that could not be read (unknown type); they are kept and saved back as is. */
    public int unreadableCount() {
        return unreadable.size();
    }

    @Override
    public ListTag serializeNBT() {
        ListTag list = new ListTag();
        for (T doc : docs) list.add(codec.write(doc));
        for (CompoundTag raw : unreadable) list.add(raw.copy());
        return list;
    }

    @Override
    public void deserializeNBT(ListTag list) {
        docs.clear();
        unreadable.clear();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() != Tag.TAG_COMPOUND) continue;
            CompoundTag tag = list.getCompound(i);
            T doc = codec.read(tag);
            if (doc != null) docs.add(doc);
            else unreadable.add(tag.copy());
        }
    }
}
