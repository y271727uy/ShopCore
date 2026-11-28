# KubeJS 集成

ShopCore 带一个 KubeJS 插件（`integration.kubejs.ShopcoreKubeJSPlugin`，由 `kubejs.plugins.txt` 加载）。没装 KubeJS 时插件不会被加载，ShopCore 照常运行。

脚本能用的就是公开 API（`api` 包）：`api` 有什么，脚本就能用什么；`core` 的内部零件脚本碰不到。各零件的含义见 [店铺 API](shop-api.md)。

## 注册店铺（startup_scripts）

店铺方块用 KubeJS 方块类型 `shopcore:shop` 注册。KubeJS 方块原有的能力（贴图、模型、硬度、声音、掉落、方块物品）照常可用，`.shop(...)` 指定店铺定义：

```js
StartupEvents.registry('block', e => {
  e.create('fruit_stall', 'shopcore:shop')
    .displayName('水果摊')
    .hardness(2)
    .shop(
      ShopPresets.linearQueue('kubejs:fruit_stall',
          AcceptedItems.priced()
            .add('minecraft:apple', 4)
            .add('minecraft:sweet_berries', 3)
            .build())
        .withConsumerSource(ConsumerSources.villager())
        .withOpeningHours(OpeningHours.DAY)
        .withoutDebugDeliveryMessages()
    )
})
```

- ShopCore 会自动注册同 ID 的方块实体类型，以及日报物品 `<id>_daily`（如 `kubejs:fruit_stall_daily`），日报使用共享模板和报纸模型。
- `.displayName(...)` 同时作为店铺名（`ShopDefinition.displayName()` 的翻译 `shop.<命名空间>.<路径>`），日报标题会显示为“水果摊日报”。没有设置时需要自己提供这条翻译。
- 不写 `.shop(...)` 会在启动时报错。

## 事件（server_scripts）

事件组 `ShopCoreEvents`，都在状态提交之后触发，只能观察，不能取消：

| 事件 | 额外字段 |
| --- | --- |
| `shopOpened` | — |
| `shopClosed` | `reason`：`PLAYER` / `AUTOMATIC` / `REMOVED`（可与 `ShopClosedReason` 比较） |
| `orderCreated`、`orderEnded` | `order`（`OrderSnapshot`）、`status`（`OrderStatus`） |
| `consumerArrived`、`consumerDeparting` | `consumer`（实体） |
| `delivered` | `player`、`receipt`、`delivered`（交付前的物品）、`count` |
| `reputationChanged` | `before`、`after`、`change` |
| `sellingBinSold` | `level`、`pos`、`recipeId`、`sold`、`batches`、`output`、`boundAccount`、`tax`（`TaxQuote` 或 null） |

除 `sellingBinSold` 外，所有店铺事件都有 `shop`（方块实体）、`shopId`（定义 ID）、`level`、`pos`。

```js
ShopCoreEvents.orderEnded(e => {
  if (e.status == OrderStatus.EXPIRED) {
    console.info(e.shopId + ' 有一单过期了')
  }
})

ShopCoreEvents.shopClosed(e => {
  if (e.reason == ShopClosedReason.AUTOMATIC) {
    console.info(e.shopId + ' 打烊了')
  }
})
```

## 全局变量

| 分类 | 名称 |
| --- | --- |
| 搭店铺 | `ShopPresets`、`ShopDefinition`、`OpeningHours`、`OpeningRule`、`OrderSettings`、`AcceptedItems`、`MenuSource`、`MenuListing`、`ConsumerSources`、`EasyNpcConsumer`、`QueueConsumers`、`LinearQueue`、`CounterQueue`、`BlockPos` |
| 运行与统计 | `ShopcoreShops`、`ShopDailies`、`ShopClosedReason`、`OrderStatus`、`FoodFreshness` |
| 经济 | `ShopcorePrices`、`ShopcoreMenus`、`ShopcoreCurrency`、`ShopcoreCheckout`、`CheckoutInput`、`ShopcoreTax`、`SellingBinMarket` |
| 其他 | `ShopcoreApi`（版本与能力查询） |

例：每次交付后读取这家店今日的销量，以及交付物品的市场价加成。

```js
ShopCoreEvents.delivered(e => {
  const stats = ShopDailies.today(e.level, e.shopId)
  console.info(e.shopId + ' 今日已售 ' + stats.totalSold())
  console.info('市场加成 ' + SellingBinMarket.priceBonus(e.level, e.delivered.id))
})
```

物品 ID、`ResourceLocation`、文本等参数可以直接写字符串，由 KubeJS 自动转换。

## 目前做不到的

- `core` 里写死的玩法零件（顾客类型、特殊顾客、订单形态、需求池、柜台队列）还没进入 API，脚本同样无法配置。它们进入 API 后会一并开放给脚本。
- 事件只能观察，不能拦截或修改结果。
