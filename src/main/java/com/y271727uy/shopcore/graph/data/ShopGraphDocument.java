package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import net.minecraft.nbt.TagParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One saved shop graph file: the shop itself ({@link #shop}, read by the script backends) and the node graph the
 * editor draws it with ({@link #graph}, nodes, edges and layout; only the editor reads it).
 * <p>
 * Stored as LDLib-persisted NBT: {@link #writeSnbt}/{@link #readSnbt} for readable, diffable text,
 * {@link #write}/{@link #read} for binary NBT.
 */
public class ShopGraphDocument implements IPersistedSerializable {
    /** Current file format. Bump it when a stored field changes meaning, and migrate older files on load. */
    public static final int FORMAT = 1;

    @Persisted
    public int format = FORMAT;
    @Persisted(subPersisted = true)
    public final ShopDoc shop = new ShopDoc();
    @Persisted(subPersisted = true)
    public final BaseGraph graph = new BaseGraph();

    @Override
    public void deserializeNBT(CompoundTag tag) {
        int stored = tag.contains("format") ? tag.getInt("format") : FORMAT;
        if (stored > FORMAT) {
            throw new IllegalArgumentException("Shop graph format " + stored + " is newer than supported (" + FORMAT
                    + "); update ShopCore to open it");
        }
        IPersistedSerializable.super.deserializeNBT(tag);
        format = FORMAT;
    }

    public static ShopGraphDocument fromTag(CompoundTag tag) {
        ShopGraphDocument document = new ShopGraphDocument();
        document.deserializeNBT(tag);
        return document;
    }

    /** Pretty-printed SNBT. */
    public String toSnbt() {
        return new SnbtPrinterTagVisitor().visit(serializeNBT());
    }

    public static ShopGraphDocument fromSnbt(String snbt) throws CommandSyntaxException {
        return fromTag(TagParser.parseTag(snbt));
    }

    public void writeSnbt(Path file) throws IOException {
        createParent(file);
        Files.writeString(file, toSnbt(), StandardCharsets.UTF_8);
    }

    public static ShopGraphDocument readSnbt(Path file) throws IOException {
        try {
            return fromSnbt(Files.readString(file, StandardCharsets.UTF_8));
        } catch (CommandSyntaxException e) {
            throw new IOException("Invalid shop graph file " + file + ": " + e.getMessage(), e);
        }
    }

    public void write(Path file) throws IOException {
        createParent(file);
        NbtIo.write(serializeNBT(), file.toFile());
    }

    public static ShopGraphDocument read(Path file) throws IOException {
        CompoundTag tag = NbtIo.read(file.toFile());
        if (tag == null) throw new IOException("Missing shop graph file " + file);
        return fromTag(tag);
    }

    private static void createParent(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
    }
}
