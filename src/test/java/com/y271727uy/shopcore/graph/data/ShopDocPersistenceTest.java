package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The doc containers ({@link DocTypes}, {@link DocSlot}, {@link DocList}) with hand-written test docs. LDLib's
 * {@code @Persisted} field persistence needs a booted game, so the real shop docs are checked by
 * {@code GraphDataGameTest} instead.
 */
class ShopDocPersistenceTest {
    /** Test doc base that saves itself by hand, without LDLib's field persistence. */
    abstract static class Shape implements IPersistedSerializable {
        int size;

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("size", size);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            size = tag.getInt("size");
        }
    }

    static final class Circle extends Shape {
    }

    static final class Square extends Shape {
    }

    private static DocTypes<Shape> shapes() {
        return new DocTypes<Shape>("shape")
                .register("circle", Circle.class, Circle::new)
                .register("square", Square.class, Square::new);
    }

    private static <T extends Shape> T sized(T shape, int size) {
        shape.size = size;
        return shape;
    }

    @Test
    void slotStoresTheTypeIdAndReadsTheRightClass() {
        DocTypes<Shape> types = shapes();
        DocSlot<Shape> slot = new DocSlot<>(types, sized(new Square(), 4));
        CompoundTag tag = slot.serializeNBT();
        assertEquals("square", tag.getString(DocTypes.TYPE_KEY));

        DocSlot<Shape> read = new DocSlot<>(types);
        read.deserializeNBT(tag);
        assertEquals(4, assertInstanceOf(Square.class, read.get()).size);
    }

    @Test
    void emptySlotRoundTripsAsEmpty() {
        DocSlot<Shape> read = new DocSlot<>(shapes(), sized(new Circle(), 1));
        read.deserializeNBT(new DocSlot<>(shapes()).serializeNBT());
        assertTrue(read.isEmpty());
    }

    @Test
    void unknownSlotTypeIsKeptAndWrittenBack() {
        CompoundTag future = new CompoundTag();
        future.putString(DocTypes.TYPE_KEY, "hexagon");
        future.putInt("sides", 6);
        DocSlot<Shape> slot = new DocSlot<>(shapes());
        slot.deserializeNBT(future);
        assertNull(slot.get());
        assertTrue(slot.hasUnreadable());
        assertEquals(future, slot.serializeNBT());

        slot.set(new Circle());
        assertEquals("circle", slot.serializeNBT().getString(DocTypes.TYPE_KEY));
    }

    @Test
    void listKeepsOrderAndUnknownEntries() {
        DocList<Shape> list = DocList.typed(shapes());
        list.add(sized(new Circle(), 1));
        list.add(sized(new Square(), 2));
        list.add(sized(new Circle(), 3));
        ListTag tag = list.serializeNBT();
        CompoundTag future = new CompoundTag();
        future.putString(DocTypes.TYPE_KEY, "hexagon");
        tag.add(future);

        DocList<Shape> read = DocList.typed(shapes());
        read.deserializeNBT(tag);
        assertEquals(List.of(1, 2, 3), read.stream().map(shape -> shape.size).toList());
        assertInstanceOf(Square.class, read.get(1));
        assertEquals(1, read.unreadableCount());
        assertEquals(4, read.serializeNBT().size());
    }

    @Test
    void plainListNeedsNoTypeIds() {
        DocList<Circle> list = DocList.of(Circle::new);
        list.add(sized(new Circle(), 7));
        ListTag tag = list.serializeNBT();
        assertTrue(tag.getCompound(0).getString(DocTypes.TYPE_KEY).isEmpty());

        DocList<Circle> read = DocList.of(Circle::new);
        read.deserializeNBT(tag);
        assertEquals(7, read.get(0).size);
    }

    @Test
    void registryRejectsDuplicatesAndUnregisteredDocs() {
        DocTypes<Shape> types = shapes();
        assertThrows(IllegalArgumentException.class, () -> types.register("circle", Square.class, Square::new));
        assertThrows(IllegalArgumentException.class, () -> types.register("round", Circle.class, Circle::new));
        assertThrows(IllegalArgumentException.class, () -> types.idOf(new Shape() {
        }));
        assertEquals(List.of("circle", "square"), List.copyOf(types.ids()));
        assertNull(types.create("hexagon"));
    }

    @Test
    void listRejectsNullEntries() {
        DocList<Shape> list = DocList.typed(shapes());
        assertThrows(NullPointerException.class, () -> list.add(null));
    }
}
