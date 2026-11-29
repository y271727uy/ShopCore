package com.y271727uy.shopcore.graph.shop.nodes.menu;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.shop.port.MenuChain;

/** One accepted item with its price, appended to the incoming menu chain ({@code .add(item, basic, add, reputation)}). */
@LDLRegister(name = "shopcore_priced_item", group = "shopcore.graph.menu")
public class PricedItemNode extends ShopGraphNode {
    @InputPort(name = "上一项")
    public MenuChain previous;
    @OutputPort(name = "菜单")
    public MenuChain out;

    @Configurable(name = "物品或标签")
    public String item = "minecraft:apple";
    @Configurable(name = "基础价")
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int basic = 1;
    @Configurable(name = "附加价")
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int add = 0;
    @Configurable(name = "声望")
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int reputation = 0;

    @Override
    public int getMinWidth() {
        return 120;
    }

    @Override
    public void process() {
        MenuChain chain = previous == null ? new MenuChain() : previous;
        out = chain.with(new PricedItemDoc(item, basic, add, reputation));
    }
}
