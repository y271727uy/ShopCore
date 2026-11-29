package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * A family of doc classes sharing a base type (queues, consumer sources, opening rules), told apart in storage by
 * a type id under {@value #TYPE_KEY}, the same convention LDLib uses for graph nodes. Type ids are part of the
 * save format: once released, never rename one.
 */
public final class DocTypes<T extends IPersistedSerializable> implements DocCodec<T> {
    /** Tag key holding the type id, as in LDLib's node storage. */
    public static final String TYPE_KEY = "_type";

    private final String family;
    private final Map<String, Supplier<? extends T>> factories = new LinkedHashMap<>();
    private final Map<Class<?>, String> ids = new LinkedHashMap<>();

    public DocTypes(String family) {
        this.family = Objects.requireNonNull(family, "family");
    }

    /** Registers {@code type} under {@code id}; {@code factory} must create a fresh, default doc of exactly that class. */
    public <D extends T> DocTypes<T> register(String id, Class<D> type, Supplier<D> factory) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(factory, "factory");
        if (factories.containsKey(id)) throw new IllegalArgumentException(family + " type id already registered: " + id);
        if (ids.containsKey(type)) throw new IllegalArgumentException(family + " class already registered: " + type.getName());
        factories.put(id, factory);
        ids.put(type, id);
        return this;
    }

    public String family() {
        return family;
    }

    public Set<String> ids() {
        return Collections.unmodifiableSet(factories.keySet());
    }

    /** The id {@code doc}'s class is registered under. */
    public String idOf(T doc) {
        String id = ids.get(Objects.requireNonNull(doc, "doc").getClass());
        if (id == null) throw new IllegalArgumentException("Unregistered " + family + " doc: " + doc.getClass().getName());
        return id;
    }

    /** A fresh default doc of type {@code id}, or {@code null} when no such type is registered. */
    @Nullable
    public T create(String id) {
        Supplier<? extends T> factory = factories.get(id);
        return factory == null ? null : factory.get();
    }

    @Override
    public CompoundTag write(T doc) {
        CompoundTag tag = doc.serializeNBT();
        tag.putString(TYPE_KEY, idOf(doc));
        return tag;
    }

    @Override
    @Nullable
    public T read(CompoundTag tag) {
        T doc = create(tag.getString(TYPE_KEY));
        if (doc != null) doc.deserializeNBT(tag);
        return doc;
    }
}
