package com.y271727uy.shopcore.api.consumer;

import java.util.List;
import java.util.Objects;

/**
 * Which {@link ConsumerSources} preset a consumer source was made from, so tools (such as the shop graph editor)
 * can show or rewrite it. A preset whose mod is missing still reports the preset that was asked for, although its
 * consumers fall back to villagers.
 *
 * @param easyNpcTypes the Easy NPC types of an {@link Kind#EASY_NPC} preset, in the order given; empty otherwise
 */
public record ConsumerPreset(Kind kind, List<EasyNpcConsumer> easyNpcTypes) {
    public enum Kind {
        VILLAGER,
        EASY_NPC,
        TOUHOU_LITTLE_MAID
    }

    public ConsumerPreset {
        Objects.requireNonNull(kind, "kind");
        easyNpcTypes = List.copyOf(easyNpcTypes);
    }

    public static ConsumerPreset of(Kind kind) {
        return new ConsumerPreset(kind, List.of());
    }
}
