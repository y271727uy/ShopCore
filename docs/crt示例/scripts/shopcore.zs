import mods.shopcore.ShopCore;
import crafttweaker.api.text.Component;

println("[ShopCore] CraftTweaker 集成已加载，API " + ShopCore.apiVersion());

// 开店 / 关店
events.register<mods.shopcore.event.ShopOpenedEvent>(event => {
    println("[ShopCore] " + event.shopId.toString() + " 开门营业");
});

events.register<mods.shopcore.event.ShopClosedEvent>(event => {
    // reason: "PLAYER" / "AUTOMATIC" / "REMOVED"
    println("[ShopCore] " + event.shopId.toString() + " 关门，原因 " + event.reason);
});

// 订单
events.register<mods.shopcore.event.ShopOrderCreatedEvent>(event => {
    for item in event.items {
        println("[ShopCore] " + event.shopId.toString() + " 新订单：" + item.registryName.toString() + " x" + item.amount);
    }
});

events.register<mods.shopcore.event.ShopOrderEndedEvent>(event => {
    // status: "COMPLETED" / "EXPIRED" / "CANCELLED"
    println("[ShopCore] " + event.shopId.toString() + " 订单结束：" + event.status);

    // 贱一点：订单过期就扣 5 点声望，让顾客的怨气落到实处
    if (event.status == "EXPIRED") {
        ShopCore.addReputation(event.shop, -5);
    }
});

// 顾客
events.register<mods.shopcore.event.ShopConsumerArrivedEvent>(event => {
    println("[ShopCore] " + event.shopId.toString() + " 来了一位顾客：" + event.consumer.registryName.toString());
});

// 交付：顺便查今日销量和市场价
events.register<mods.shopcore.event.ShopDeliveredEvent>(event => {
    var sold = ShopCore.todaySold(event.level, event.shopId);
    var bonus = ShopCore.marketPriceBonus(event.level, event.delivered.registryName);
    println("[ShopCore] 交付 " + event.delivered.registryName.toString() + " x" + event.count
        + "，本店今日已售 " + sold + "，市场加成 " + bonus);
    // 想发给玩家看（调试用，默认不发）。sendMessage 在 ServerPlayer 上会报 "Ambiguous call"，要用 displayClientMessage：
    // event.player.displayClientMessage(Component.literal("..."), false);
});

//  声望
events.register<mods.shopcore.event.ShopReputationChangedEvent>(event => {
    println("[ShopCore] " + event.shopId.toString() + " 声望 " + event.before + " -> " + event.after);
});

// 出货箱结算
events.register<mods.shopcore.event.SellingBinSoldEvent>(event => {
    if (event.bound) {
        println("[ShopCore] 出货箱卖出 " + event.sold.registryName.toString() + " x" + event.sold.amount
            + "，到账 " + event.netAmount + "（税 " + event.taxAmount + "）");
    } else {
        println("[ShopCore] 出货箱卖出 " + event.sold.registryName.toString() + " x" + event.sold.amount + "，产出放回箱内");
    }
});
