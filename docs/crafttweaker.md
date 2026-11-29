# CraftTweaker 集成

代码在 `integration/crafttweaker/`，通过 CraftTweaker 的 `@ZenRegister` 注解被发现；没装 CraftTweaker 时这些类不会被加载。

## 注册店铺：`#loader shopcore`

CraftTweaker 的普通脚本在注册阶段之后才运行，赶不上注册方块。ShopCore 为此加了一个专用加载器 `shopcore`：文件第一行写 `#loader shopcore` 的脚本，会在方块注册事件里由 ShopCore 主动运行（CraftTweaker 已在自己的构造阶段完成初始化），所以能注册店铺。

```zenscript
#loader shopcore
import mods.shopcore.Shops;

Shops.linearQueue("snack_stand")          // 或 Shops.counterQueue(...)
    .name("小吃摊")
    .model("minecraft:block/barrel")
    .accept("minecraft:bread", 5, 1, 2)    // 物品, 基础价, 附加价, 声望
    .accept("minecraft:cookie", 2)         // 物品, 价格
    .openingHours("DAY")
    .register();
```

| 方法 | 说明 |
| --- | --- |
| `Shops.linearQueue(id)` / `Shops.counterQueue(id)` | 开始声明一家店；ID 不写命名空间时为 `shopcore:<id>` |
| `name(text)` | 方块、物品和日报的名字（不需要语言文件） |
| `model(modelId)` | 方块模型，随店铺朝向旋转；默认 `shopcore:block/test_shop` |
| `hardness(value)` | 方块硬度，默认 2 |
| `accept(item, price)` / `accept(item, basic, add, reputation)` | 顾客接受的物品或 `#标签`，至少一个 |
| `villagers()` / `easyNpc("zombie", ...)` / `touhouLittleMaid()` | 顾客来源，默认村民 |
| `openingHours("ALL_DAY" / "DAY" / "NIGHT")` | 营业时间，默认全天 |
| `minimumListings(n)` | 开店所需最少菜单项，默认 1 |
| `requireNonSauce(n)` / `requireListingsWithout(n, tag)` | 额外开店规则 |
| `queueLength(n)` | 柜台队列的排队位数，默认 3 |
| `debugDeliveryMessages(true)` | 打开交付调试消息，默认关 |
| `register()` | 完成声明 |

每家店自动得到方块、方块物品、方块实体类型和日报物品 `<id>_daily`，全部进入 ShopCore 的创造标签页。不需要任何资源文件：名字由脚本给出，方块掉落自身，方块状态和物品模型由 ShopCore 生成到 `<游戏目录>/shopcore/scripted_assets` 并作为内置资源包加载。

注意：

- 这类脚本只在启动时运行一次，改完要重启游戏，`/reload` 不会重跑。
- 运行时物品还没注册，物品只能写字符串 ID，不能用 `<item:...>` 尖括号。
- 服务端和客户端必须用同一份脚本，否则注册表对不上，进不了服。
- 放进世界后不要再改店铺 ID。
- 注释里不要写加载器指令的原文（`#loader ...`），CraftTweaker 的预处理器会把它也当成指令，报“Multiple script loaders found”。

## `mods.shopcore.ShopCore`

| 方法 | 说明 |
| --- | --- |
| `apiVersion()` | ShopCore API 版本 |
| `isShop(blockEntity)` | 是否为 ShopCore 店铺 |
| `getReputation(blockEntity)` / `addReputation(blockEntity, amount)` | 读 / 改店铺声望（负数扣除，最低 0） |
| `todaySold(level, shopId)` / `todaySoldOf(level, shopId, itemId)` | 今日销量（全部 / 某个物品），按店铺定义 ID 合计 |
| `servedRottenFoodToday(level, shopId)` | 今天是否交付过腐败食物 |
| `marketPriceBonus(level, itemId)` / `recordMarketSale(level, itemId, count)` | 出货箱市场价加成 / 记一笔场外销售 |
| `taxAmount(gross, exempt)` / `afterTax(gross, exempt)` | 销售税额 / 税后金额 |

## 事件

用 `events.register<类型>(event => { ... });` 监听，都只能观察，不能取消。

| 类型（`mods.shopcore.event.`） | 字段 |
| --- | --- |
| 所有店铺事件（`ShopEvent`） | `shop`、`shopId`、`level`（ServerLevel）、`pos` |
| `ShopOpenedEvent` | — |
| `ShopClosedEvent` | `reason`：`"PLAYER"` / `"AUTOMATIC"` / `"REMOVED"` |
| `ShopOrderCreatedEvent`、`ShopOrderEndedEvent` | `orderId`、`status`（字符串）、`items`（带需求数量的物品数组）、`createdTime`、`expiresTime` |
| `ShopConsumerArrivedEvent`、`ShopConsumerDepartingEvent` | `consumer` |
| `ShopDeliveredEvent` | `player`、`delivered`（交付前的物品）、`count` |
| `ShopReputationChangedEvent` | `before`、`after`、`change` |
| `SellingBinSoldEvent`（不是店铺事件） | `level`、`pos`、`recipeId`、`sold`、`batches`、`output`、`bound`、`boundAccount`、`grossAmount`、`taxAmount`、`netAmount` |

枚举类的值（关店原因、订单状态）以字符串给出，直接和 `"EXPIRED"` 这类字符串比较即可。

## 示例

```zenscript
import mods.shopcore.ShopCore;

// 订单过期扣 5 点声望
events.register<mods.shopcore.event.ShopOrderEndedEvent>(event => {
    if (event.status == "EXPIRED") {
        ShopCore.addReputation(event.shop, -5);
    }
});
```

完整示例见开发环境的 `run/scripts/shopcore.zs`。
