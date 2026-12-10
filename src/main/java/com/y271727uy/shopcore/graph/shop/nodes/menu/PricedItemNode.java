package com.y271727uy.shopcore.graph.shop.nodes.menu;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.editor.configurator.ConfiguratorGroup;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.editor.ui.Pickers;
import com.y271727uy.shopcore.graph.shop.port.MenuChain;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * One accepted item with its price, appended to the incoming menu chain ({@code .add(item, basic, add, reputation)}).
 * The item is picked from the registry; a tag, when set, replaces it.
 */
@LDLRegister(name = PricedItemNode.NAME, group = GraphLang.GROUP + "menu")
public class PricedItemNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "priced_item";

    @InputPort(name = GraphLang.PORT + "previous")
    public MenuChain previous;
    @OutputPort(name = GraphLang.PORT + "menu")
    public MenuChain out;

    @Configurable(name = GraphLang.FIELD + "item")
    public Item item = Items.APPLE;
    /** Item tag id without {@code #}; when set, the entry accepts the whole tag instead of {@link #item}. */
    @Persisted
    public String tag = "";
    @Configurable(name = GraphLang.FIELD + "basic", tips = GraphLang.FIELD + "basic" + GraphLang.TIP_SUFFIX)
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int basic = 1;
    @Configurable(name = GraphLang.FIELD + "add", tips = GraphLang.FIELD + "add" + GraphLang.TIP_SUFFIX)
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int add = 0;
    @Configurable(name = GraphLang.FIELD + "reputation", tips = GraphLang.FIELD + "reputation" + GraphLang.TIP_SUFFIX)
    @NumberRange(range = {0, Integer.MAX_VALUE})
    public int reputation = 0;

    @Override
    public int defaultWidth() {
        return 140;
    }

    @Override
    public void buildConfigurator(ConfiguratorGroup father) {
        super.buildConfigurator(father);
        father.addConfigurators(Pickers.itemTag(GraphLang.FIELD + "tag", () -> tag, value -> tag = value.trim()));
    }

    /** The accepted item or tag as written to scripts: {@code minecraft:apple} or {@code #forge:fruits}. */
    public String itemOrTag() {
        if (!tag.isBlank()) return "#" + tag.trim();
        if (item == null || item == Items.AIR) return "";
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public void process() {
        MenuChain chain = input("previous", previous);
        if (chain == null) chain = new MenuChain();
        out = chain.with(new PricedItemDoc(itemOrTag(), basic, add, reputation), getGUID());
    }
}
