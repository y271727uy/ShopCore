package com.y271727uy.shopcore.graph.shop.nodes;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.editor.configurator.ConfiguratorGroup;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.BlockSound;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.editor.ui.Pickers;
import com.y271727uy.shopcore.graph.shop.port.MenuChain;
import com.y271727uy.shopcore.graph.shop.port.RuleChain;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The graph's end: one shop block with its definition. Processing it assembles a {@link ShopDoc}. */
@LDLRegister(name = ShopNode.NAME, group = GraphLang.GROUP + "shop")
public class ShopNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "shop";
    private static final Pattern INDEXED_PATH = Pattern.compile("(menu|rules)\\[(\\d+)]");

    @InputPort(name = GraphLang.PORT + "menu")
    public MenuChain menu;
    @InputPort(name = GraphLang.PORT + "consumers")
    public ConsumerDoc consumers;
    @InputPort(name = GraphLang.PORT + "queue")
    public QueueDoc queue;
    @InputPort(name = GraphLang.PORT + "rules")
    public RuleChain rules;

    @Configurable(name = GraphLang.FIELD + "shop_id", tips = GraphLang.FIELD + "shop_id" + GraphLang.TIP_SUFFIX)
    public String id = "kubejs:my_shop";
    @Configurable(name = GraphLang.FIELD + "display_name", tips = GraphLang.FIELD + "display_name" + GraphLang.TIP_SUFFIX)
    public String displayName = "";
    /** Block texture for all faces; picked with a search box. */
    @Persisted
    public String texture = "minecraft:block/barrel_side";
    @Configurable(name = GraphLang.FIELD + "sound")
    public BlockSound sound = BlockSound.WOOD;
    @Configurable(name = GraphLang.FIELD + "hardness")
    @NumberRange(range = {-1, 100})
    public float hardness = 2.0F;
    @Configurable(name = GraphLang.FIELD + "hours")
    public OpeningHours hours = OpeningHours.ALL_DAY;
    @Configurable(name = GraphLang.FIELD + "minimum_listings", tips = GraphLang.FIELD + "minimum_listings" + GraphLang.TIP_SUFFIX)
    @NumberRange(range = {0, 64})
    public int minimumListings = 1;
    @Configurable(name = GraphLang.FIELD + "debug_delivery", tips = GraphLang.FIELD + "debug_delivery" + GraphLang.TIP_SUFFIX)
    public boolean debugDeliveryMessages = false;

    /** The shop assembled by the last {@link #process()}; not saved. */
    @Nullable
    public transient ShopDoc built;
    private transient List<String> menuSources = List.of();
    private transient List<String> ruleSources = List.of();

    @Override
    public int defaultWidth() {
        return 160;
    }

    @Override
    public void buildConfigurator(ConfiguratorGroup father) {
        super.buildConfigurator(father);
        father.addConfigurators(Pickers.blockTexture(GraphLang.FIELD + "texture", () -> texture,
                value -> texture = value.trim()));
    }

    @Override
    public void process() {
        ShopDoc shop = new ShopDoc();
        shop.id = id.trim();
        shop.block.displayName = displayName.trim();
        shop.block.texture = texture.trim();
        shop.block.sound = sound.id();
        shop.block.hardness = hardness;
        shop.hours = hours;
        shop.minimumListings = minimumListings;
        shop.debugDeliveryMessages = debugDeliveryMessages;

        MenuChain menuIn = input("menu", menu);
        menuSources = menuIn == null ? List.of() : menuIn.sources();
        if (menuIn != null) shop.menu.addAll(menuIn.items());
        RuleChain rulesIn = input("rules", rules);
        ruleSources = rulesIn == null ? List.of() : rulesIn.sources();
        if (rulesIn != null) shop.rules.addAll(rulesIn.rules());
        // Unwired inputs mean "missing": the validator reports them, the defaults must not hide them.
        shop.consumers.set(input("consumers", consumers));
        shop.queue.set(input("queue", queue));
        built = shop;
    }

    /**
     * The GUID of the node that produced the part of {@link #built} at {@code path} (see
     * {@link com.y271727uy.shopcore.graph.compile.DocProblem#path()}); this node for its own settings.
     */
    public String sourceOf(String path) {
        Matcher indexed = INDEXED_PATH.matcher(path);
        if (indexed.lookingAt()) {
            List<String> sources = indexed.group(1).equals("menu") ? menuSources : ruleSources;
            int index = Integer.parseInt(indexed.group(2));
            if (index < sources.size()) return sources.get(index);
        }
        String root = path.contains(".") ? path.substring(0, path.indexOf('.')) : path;
        if (root.equals("queue") || root.equals("consumers")) {
            String upstream = upstreamGuid(root);
            if (upstream != null) return upstream;
        }
        return getGUID();
    }
}
