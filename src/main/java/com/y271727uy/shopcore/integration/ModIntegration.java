package com.y271727uy.shopcore.integration;

import net.minecraftforge.fml.ModList;

/**
 * 可选模组集成的统一加载判定。
 * <p>
 * 所有集成在调用目标模组 API 之前都应先通过这里判定，例如
 * {@code ModIntegration.SERENE_SEASONS.isLoaded()}。直接引用目标模组类的代码
 * 应放在单独的桥接类中，只在判定通过后调用，避免模组缺失时触发 NoClassDefFoundError。
 * <p>
 * 新增集成时在此添加一个常量即可。
 */
public enum ModIntegration {
    LIST("list"),
    EASY_NPC("easy_npc"),
    TOUHOU_LITTLE_MAID("touhou_little_maid"),
    SERENE_SEASONS("sereneseasons"),
    FARMERS_TALES("farmerstales");

    private final String modId;
    private volatile Boolean loaded;

    ModIntegration(String modId) {
        this.modId = modId;
    }

    public String modId() {
        return modId;
    }

    /**
     * 首次调用时查询 {@link ModList} 并缓存结果。
     * ModList 尚未就绪时返回 false 且不缓存，下次调用会重新判定。
     */
    public boolean isLoaded() {
        Boolean cached = loaded;
        if (cached != null) {
            return cached;
        }

        ModList modList = ModList.get();
        if (modList == null) {
            return false;
        }

        boolean result = modList.isLoaded(modId);
        loaded = result;
        return result;
    }
}
