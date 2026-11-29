package com.y271727uy.shopcore.graph.shop.nodes;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.shop.port.MenuChain;
import com.y271727uy.shopcore.graph.shop.port.RuleChain;

/** The graph's end: one shop block with its definition. Processing it assembles a {@link ShopDoc}. */
@LDLRegister(name = "shopcore_shop", group = "shopcore.graph.shop")
public class ShopNode extends ShopGraphNode {
    @InputPort(name = "菜单")
    public MenuChain menu;
    @InputPort(name = "顾客")
    public ConsumerDoc consumers;
    @InputPort(name = "队列")
    public QueueDoc queue;
    @InputPort(name = "开店规则")
    public RuleChain rules;

    @Configurable(name = "店铺 ID")
    public String id = "kubejs:my_shop";
    @Configurable(name = "名字")
    public String displayName = "";
    @Configurable(name = "贴图")
    public String texture = "minecraft:block/barrel_side";
    @Configurable(name = "营业时间")
    public OpeningHours hours = OpeningHours.ALL_DAY;
    @Configurable(name = "最少上架")
    @NumberRange(range = {0, 64})
    public int minimumListings = 1;

    /** The shop assembled by the last {@link #process()}; not saved. */
    public transient ShopDoc built;

    @Override
    public int getMinWidth() {
        return 140;
    }

    @Override
    public void process() {
        ShopDoc shop = new ShopDoc();
        shop.id = id;
        shop.block.displayName = displayName;
        shop.block.texture = texture;
        shop.hours = hours;
        shop.minimumListings = minimumListings;
        if (menu != null) shop.menu.addAll(menu.items());
        if (consumers != null) shop.consumers.set(consumers);
        if (queue != null) shop.queue.set(queue);
        if (rules != null) shop.rules.addAll(rules.rules());
        built = shop;
    }
}
