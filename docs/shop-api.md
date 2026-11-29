# 店铺 API：预制店铺与零件

测试店铺是公开 API 的使用示例。它通过 `api` 提供配置、调用运行入口和处理玩法效果；店铺运行、顾客管理及订单交付的接线由内部实现负责。

这条边界也适用于模组自己的玩法代码。缺少能力时补充公开合同，避免在玩法里直接引用 `core`。API 的内部实现仍负责装配和调用核心服务。

## 两类入口

| 入口 | 当前提供的能力 |
| --- | --- |
| `api.factory.ShopPresets` | `linearQueue(...)`：配好默认行为的直线排队店铺；`counterQueue(...)`：同样配置的柜台排队店铺 |
| `api.menu` | `MenuSource` 菜单来源接口、`MenuListing` 手动定价单品、`AcceptedItems` + `MenuSource.playerConfigured(...)` 玩家录入菜单 |
| `api.menu.ShopcoreMenus` | 标签菜单注册、候选商品查询与匹配 |
| `api.consumer` | `QueueConsumers` 顾客组配置、`ConsumerSource`/`ConsumerSources` 顾客来源、`ConsumerQueue` 排队方式（`LinearQueue` 直线队列、`CounterQueue` 柜台队列：一个服务位加若干固定排队位，`CounterQueue.straight(n)` 在服务位后面排成一列）、交互和归属接口 |
| `api.order` | 订单周期与有效期、成功交付通知 |
| `api.order.delivery` | `FoodFreshness`：交付食物的新鲜度（新鲜/变质/腐败）与对应的交付加成 |
| `api.economic` | 价格查询、结账计算、货币操作及其公开数据类型 |
| `api.economic.tax` | `ShopcoreTax.calculate(gross, exempt)` 返回 `TaxQuote`：出货箱结算使用的累进税（≤1000 免税、≤5000 5%、以上 15%） |
| `api.gameplay.sellingbin` | 出货箱市场：`SellingBinMarket` 查询物品市场价加成（总值与浮动/季节/虚拟库存/长期四层 `MarketPriceBonus`）、向市场记录场外销售；`event/SellingBinSoldEvent` 在每次出货箱结算后发出 |
| `api.shop` | 店铺定义 `ShopDefinition`、方块宿主与注册（`ShopBlockEntity`、`ShopRegistrar` 等） |
| `api.shop.runtime` | 运行接口 `ShopRuntime`/`ShopRuntimeHost`、`ShopcoreShops`、状态快照、反馈回调与结算账户操作 |
| `api.shop.runtime.event` | 店铺事件（见下文“店铺事件”） |
| `api.shop.opening` | 营业时间 `OpeningHours`；开店规则 `OpeningRule`（见下文“开店规则与声望”） |
| `api.shop.daily` | 营业统计：`ShopDailies.today(level, shopId)` 返回 `ShopDailyStats`（今日各商品交付量、是否交付过腐败食物） |
| `api.shop.ShopRegistrar` | 由 `ShopDefinition` 一次注册店铺方块、方块物品、方块实体类型和日报物品（`<名字>_daily`），不必自己写方块或物品类；注册的店铺可通过 `ShopRegistrar.allShops()` 取到，ShopCore 自己的店铺会自动进入创造模式标签页 |

脚本作者请看 [KubeJS 集成](kubejs.md)：同样的零件、店铺注册和事件都已开放给 KubeJS。

### 开店规则与声望

开店规则：`ShopDefinition.minimumListings`（`withMinimumListings(n)`）是基本规则；`withOpeningRule(rule)` / `withOpeningRules(...)` 再追加条件，全部满足才能开店，不满足时请求营业的店铺保持关闭，或在下次运行检查时关店（`ShopClosedEvent` 原因为 `AUTOMATIC`）：

| 规则 | 含义 |
| --- | --- |
| `OpeningRule.minListings(n)` | 至少 n 个启用的菜单项 |
| `OpeningRule.minListingsMatching(n, item -> ...)` | 至少 n 个菜单项能提供满足条件的物品 |
| `OpeningRule.minListingsWithout(n, tagId)` | 至少 n 个菜单项能提供不在该物品标签里的物品 |
| `OpeningRule.minNonSauceListings(n)` | 至少 n 个菜单项不只是酱料（`#shopcore:sauce` 以外），防止只卖调料也能开店 |

声望：每完成一单，店铺声望增加所交付商品的声望值之和（每件商品的 `PriceQuote.reputationValue()` × 交付数量，总和小于 0 时按 0 计），再加上品质与新鲜度加成；声望不会低于 0。读写入口：`ShopRuntime.reputation()` / `addReputation(amount)`、`ShopcoreShops.reputation(be)` / `addReputation(be, amount)`、`ShopSnapshot.reputation()`；变化时发出 `ShopReputationChangedEvent`。声望也会交给订单生成；功能解锁要求同时满足店铺/市场等级，目前所有店铺都是默认等级，所以暂时不会因声望解锁新订单类型。

### 店铺事件

所有店铺事件都继承 `ShopEvent`（提供 `shop()` 方块实体与 `shopId()` 定义 ID），在服务端线程、状态提交之后发到 Forge 总线，只用于观察，不可取消：

| 事件 | 时机 |
| --- | --- |
| `ShopOpenedEvent` | 店铺实际开始营业（营业请求开着，且营业时间与开店规则允许）；营业时间开始时自动重新开店也会触发 |
| `ShopClosedEvent` | 店铺停止营业，`reason()` 为 `PLAYER`（营业请求被关闭）、`AUTOMATIC`（仍请求营业但营业时间结束或开店规则不满足）或 `REMOVED`（营业中被拆除）；此时进行中的订单已取消 |
| `ShopOrderCreatedEvent` | 生成新订单，带 `OrderSnapshot` |
| `ShopOrderEndedEvent` | 进行中的订单结束，`status()` 为 `COMPLETED`、`EXPIRED` 或 `CANCELLED`；部分交付不触发（用 `ShopDeliveredEvent`） |
| `ShopConsumerArrivedEvent` / `ShopConsumerDepartingEvent` | 顾客到店排队 / 开始离开，与 `ShopFeedback.arrived` / `departing` 同时触发 |
| `ShopDeliveredEvent` | 玩家成功交付（已有） |
| `ShopReputationChangedEvent` | 声望变化，带 `before()`、`after()`、`change()` |

开店和关店发生在店铺的运行检查上，所以点击开店后，事件会在下一次运行检查时触发，不是立即触发。

### 出货箱市场

出货箱是相对独立的玩法，公开入口按实现位置放在 `api.gameplay.sellingbin`。市场价按物品变动，出货箱产出、村民交易和农业日报共用同一个市场：

- `SellingBinMarket.priceBonus(level, itemId)` / `breakdown(...)` / `priceBonuses(level)`：读取当前加成。一点加成等于出货箱产出区间的一档、村民交易价格的 10%。店铺可以据此让自己的定价跟随市场。
- `SellingBinMarket.recordSale(level, itemId, count)`：把出货箱以外的销售（如店铺交付）记入市场，像出货箱销售一样压低价格。只有被“计入贸易平衡”的出货箱配方收购的物品才有市场，其他物品忽略；市场变化时会同步给客户端。
- `SellingBinSoldEvent`：每个格子结算完成后在 Forge 总线发出，带配方、消耗的物品、批次、产出、绑定账户和扣税结果（未绑定时产出放回箱内、不扣税）。

季节加价仍由配方 JSON 的 `season` 字段配置；贸易平衡倍率仍在 `config/shopcore/trade_balance_multiplier.txt`。

### 日报与营业统计

每家店铺的交付都会按定义 ID 自动记录（同一定义的所有实体店合计）。用 `ShopRegistrar` 注册的店铺会同时得到一份日报物品，使用固定模板：标题为“<店铺名>日报”，内容是今日最畅销商品（达到 8 件判为出货过多）、是否交付过腐败食物和一条闲讯。店铺名来自 `ShopDefinition.displayName()`，即翻译键 `shop.<命名空间>.<路径>`（如 `shop.shopcore.monster_canteen` →“怪物食堂”），新店只需补这一条翻译，不需要为日报写物品模型或代码；所有日报物品一律显示 ShopCore 自带的报纸模型。

预制入口返回普通 `ShopDefinition`，使用的就是同一组公开零件。自行组装也创建这个定义，再交给相同的运行入口。定义描述配置，每个宿主各自持有运行状态；共享定义不会共享订单、营业请求、账户或顾客名单。自定义 `MenuSource` 如果有可变状态，应自行保证它能被多个宿主调用。

当前零件覆盖现有测试店铺的完整配置链路。`QueueConsumers` 由两个可替换的零件组成：`ConsumerSource` 决定顾客从哪里来（`ConsumerSources` 提供 Easy NPC 人形、原版村民、车万女仆等内置来源），`ConsumerQueue` 决定如何排队（目前只有 `LinearQueue`）；点单等待仍是延迟自动点单。`ConsumerQueue` 目前是标记接口，只支持内置实现，还不是任意移动策略的通用接口。复杂菜单、需求池、自定义订单策略及其他顾客适配器仍需后续开放。当前没有新增 KubeJS 注册事件或脚本绑定。

## 使用预制店铺

现有示例见 `src/main/java/com/y271727uy/shopcore/text/TestShopBlockEntity.java`。核心配置：

```java
ShopDefinition definition = ShopPresets.linearQueue(
        ResourceLocation.fromNamespaceAndPath("example", "fruit_shop"),
        MenuSource.fixed(
                new MenuListing("minecraft:apple", 4, 4),
                new MenuListing("minecraft:sweet_berries", 3, 4)));
```

菜单项参数依次为物品或已配置菜单的引用、手动单价、每单最大数量。解析沿用原菜单候选解析器。该首批接口使用普通商品需求分类和单品订单。

预设已经接好标准队列、顾客来源、订单周期和共用的交付反馈翻译（`ShopDefinition.DEFAULT_DELIVERY_MESSAGES`）。需要调整时使用返回的定义的 `with...` 方法：`withConsumerSource`、`withQueue`、`withConsumerStorageKey`（顾客名单的存档键名）、`withDeliveryMessages`（自有翻译键前缀）、`withOpeningHours`、`withDebugDeliveryMessages`（每次交付在聊天栏打一行调试信息，默认关闭，只在调试时打开）。也可以把第二个参数换成 `AcceptedItems`，使用玩家在店里录入菜单的默认菜单基础。定义 ID 标识配置/开店规则，不是实体店铺的唯一 ID；每家实体店仍创建自己的 UUID。

不想自己写方块实体时，用 `ShopRegistrar` 一次注册方块、物品和方块实体类型：

```java
private static final ShopRegistrar SHOPS = new ShopRegistrar("example");
public static final RegisteredShop FRUIT = SHOPS.shop("fruit_shop", definition);
// 模组构造函数中：SHOPS.register(modBus);
```

方块实体继承公开的 `api.shop.ShopBlockEntity`，构造时传入定义。服务端 ticker 调用 `shopRuntime().tick(serverLevel)`；拆除时调用 `shopRuntime().removed(serverLevel)`。朝向通过覆盖 `shopFacing()` 提供。宿主基类负责存档和客户端状态同步，顾客交互、删除通知及孤立顾客恢复通过公开宿主合同接入现有事件。

`ShopcoreShops.createRuntime(host, definition, facing, feedback)` 也允许现有方块实体使用组合方式。此时宿主实现 `ShopRuntimeHost`，自行转发 tick、拆除、存档与同步；不要遗漏这些生命周期入口。运行实例与宿主一一对应，不在静态字段中共享。

## 自行组合零件

```java
ShopDefinition definition = new ShopDefinition(
        ResourceLocation.fromNamespaceAndPath("example", "custom_shop"),
        MenuSource.fixed(new MenuListing("minecraft:apple", 8, 2)),
        new QueueConsumers(60L, Component.literal("正在点单..."), "ShopConsumers"),
        new OrderSettings(40L, 2400L),
        100L, // 店铺运行检查间隔
        1,    // 开店所需的最少有效商品栏位
        "example.delivery");
```

这里直接使用零件设置点单等待、订单生成周期和有效期，不需要引用 `core`。预制店铺使用同一个构造过程。

`MenuSource.listings()` 在菜单没有有效条目时提供默认商品，保留测试店铺原来的空菜单回填行为。已经保存的有效菜单优先；修改定义不直接覆盖存档菜单。暂不提供运行中编辑复杂菜单的公开接口。

## 查询、操作与玩法回调

- `ShopcoreShops.snapshot(blockEntity)` 返回只读快照。新宿主尚未初始化时返回空，不因查询创建店铺。
- `shopRuntime().status()` 获取营业请求、实际营业状态、订单/顾客数量及最近一次诊断；需要时会初始化运行数据。
- `shopRuntime().toggleOpenRequested()` 切换营业请求；开店校验仍决定实际营业状态。
- `shopRuntime().deliver(player, consumer, input)` 复用订单校验、消耗输入物品、结算、保存通知及顾客离场流程。
- `ShopcoreShops.bindSettlementAccount(...)` / `unbindSettlementAccount(...)` 操作结算账户，银行卡也使用这一入口。
- `ShopFeedback.arrived` / `departing` / `delivered` 提供玩法反馈；测试店铺在这些回调中处理粒子、日报记录和声音。

`DeliveryReceipt` 仅在成功交付后发出，携带交付前物品的防御性副本和本次消耗数量；不暴露内部订单/结算对象。订单和保存通知已提交，反馈回调不要重复结算或再次消耗物品。

运行修改在所属服务端线程执行；每次传入当前宿主所在的 `ServerLevel`。客户端只应用同步数据和读取快照。新 API 的公开方法、构造器和继承关系使用 API 类型或 Minecraft/Java 类型；内部适配实现位于 `core.shop.runtime.ConfiguredShopRuntime`。

## 行为与迁移约束

测试店铺保留 100 tick 运行检查、每 tick 顾客更新、40 tick 点单等待、20 tick 订单生成调度和 1200 tick 订单有效期。开关店、拆店、订单终止通知及提示清理由原有协调组件执行。

存档沿用 `ShopRuntime`、`TestConsumers`、`TestConsumersOrderBindings` 和原实体记忆字段；加载后的首次 tick 仍按现有策略清理旧顾客再生成。新 API 没有切换移动实现或修改粒子参数。

API 版本为 `3.0.0`。旧经济、旧菜单包及无调用的兼容壳已经删除；这是源码/二进制接口的不兼容更新，现有扩展需按下表迁移并重新编译。存档字段继续沿用原格式。

| 旧接口 | 当前用法 |
| --- | --- |
| `api.economic.*`（旧的平铺包） | `api.economic.checkout`、`api.economic.currency`、`api.economic.price` |
| `PriceProvider`、`ShopcorePrices.getPrice()` | `ShopcorePrices.findPrice()` 返回 `Optional<PriceQuote>` |
| `ShopcoreReputation` | 单品声望使用 `PriceQuote.reputationValue()`；结账声望使用 `CheckoutInput.finalReputation()` 或 `CheckoutResult.reputation()`；汇总由调用方遍历明确的物品/报价集合 |
| `checkout(input, null)` | `ShopcoreCheckout.calculate(input)`，只计算面额与声望 |
| `checkout(Price, quantity, multiplier)` | 用公开的 `CheckoutInput` 明确传入金额、声望、数量与系数 |
| `CheckoutResult.currencyReward()` / `reputationReward()` | `currency()` / `reputation()` |
| `ShopcoreCurrency.increase(account, ItemStack)` | `ShopcoreCurrency.settle(account, paymentStack)`；金额增减仍使用 `increase` / `decrease` / `adjust` |
| `api.shop_menu.ShopcoreMenus` | `api.menu.ShopcoreMenus` |
| `registerMenu(id, tag)`、`getMenu(id)` | `registerTag(id, tag)`、`findTag(id)`；查询返回标签的 `ResourceLocation`，不再返回内部菜单对象 |
| `bindMenu(Object, id)`、`MenuProvider`、`MenuBinding` | 通过 `ShopDefinition` 的 `MenuSource` 提供商品，每个 `MenuListing.reference` 指向所需菜单；不再维护任意对象绑定表 |
| `core.shop.blockentity.AbstractShopBlockEntity` | 继承公开 `api.shop.ShopBlockEntity`，或实现 `ShopRuntimeHost` 使用组合方式 |
| 解绑时的 `UNINITIALIZED` 结果 | `NO_ACCOUNT_BOUND`，准确表示尚未绑定结算账户 |
| `core` 下的顾客交互/归属兼容接口 | 使用 `api.consumer` 中的同名接口 |
| `TestShopCustomerInteraction` 事件转发壳 | 实现公开顾客交互接口，由已有 `ConsumerInteractionEvents` 统一派发 |

`CheckoutInput`、`CheckoutResult`、`CurrencyDenomination`、`CurrencyPayout`、`CurrencyStackFactory` 和 `CurrencyOperationResult` 也已从 `core.economic` 移到 `api.economic`。核心结算引擎与 SDM 适配器直接使用这些公开合同，不再额外维护一份内部同名数据类型。

价格 Tooltip、订单价格选择、订单结算和出货箱货币操作已经使用新入口。结账结果的物品堆在写入与读取时复制，面额顺序与付款明细列表不可由外部调用方修改。

## 菜单与经济零件示例

```java
// 在模组菜单初始化之后注册别名，再将别名放入店铺的菜单来源。
ShopcoreMenus.registerTag("example:wood", "#minecraft:logs");
MenuSource supplies = MenuSource.fixed(new MenuListing("example:wood", 8, 4));

// 只计算奖励；不会创建货币物品或向账户入账。
CheckoutResult reward = ShopcoreCheckout.calculate(new CheckoutInput(10, 3, 2, 3, 1.5));
// reward.totalValue() == 59；reward.reputation() == 9。
```

`ShopcoreMenus.getCandidateItems(reference)` 与订单生成共用解析器。解析顺序为 PriceSetting 已配置菜单、注册的标签别名、物品 ID、物品标签；同名 PriceSetting 菜单优先。`canAccept(reference, stack)` 按相同候选集合检查物品及 NBT。标签内容在查询时解析，随游戏标签数据更新。

`ShopcoreCheckout.checkout(input)` 创建默认货币物品；`checkout(input, factory)` 使用调用方提供的 `CurrencyStackFactory`。物品结果和账户入账是不同操作，入账通过 `ShopcoreCurrency` 执行；`settle`/`settleVerified` 读取付款堆的价值，不负责从背包移除它，调用方负责一次性提交物品消耗。

## 验证

编译继续使用现有 D 盘 Gradle：

```powershell
$env:GRADLE_USER_HOME = 'D:\document\dev\gradle\.gradle'
.\gradlew.bat --no-daemon compileJava
.\gradlew.bat --no-daemon -I gradle/consumer-regression.init.gradle verifyShopApi verifyConsumerRuntime verifyDeliveryInteraction
```

`verifyShopApi` 自动扫描整个 API 包的公开签名，检查旧兼容类型确已删除，以及测试店铺、银行卡、Jade 和价格 Tooltip 是否直接依赖 `core`；同时验证店铺实例隔离、账户绑定、存档/同步往返、旧顾客名单、结算金额守恒、货币工厂和菜单注册。顾客与交付回归继续覆盖原有移动、生命周期、订单和提示行为。这些检查不启动游戏；真实世界中的生成、交付、标签候选解析和视觉表现仍需游戏内验证。

## 结构化订单与交付结果

`ShopRuntime.orders()` 返回订单簿当前保留的所有订单，`activeOrders()` 只返回 PENDING/PARTIAL，`findOrder(UUID)` 按 ID 查询。`OrderSnapshot` 包含店铺与订单 ID、位置、顾客类型、状态、创建/到期游戏刻、品质奖励和商品明细。每行提供商品（包括 NBT）、需求量、已交付量、剩余量和单价。列表不可修改，ItemStack 在构造和读取时复制。

订单簿不是永久历史；已清理订单的查询返回 Optional.empty。订单快照描述履约状态，不包含历史银行交易记录。

```java
var result = runtime.deliver(player, consumer, player.getMainHandItem());
int delivered = result.deliveredCount();
var order = result.order();
var settlement = result.settlement();
boolean paymentFailed = settlement.isPresent() && !settlement.get().settled();
player.displayClientMessage(result.message(), false);
```

`DeliveryResult` 提供 `DeliveryStatus`、本次交付量/价值、操作后的实际手持物品副本、交付后的订单快照，以及可选的 `SettlementResult`。早期拒绝可能没有订单信息；没有结算结果表示未尝试结算。创造模式保留手持物品，交付量仍表示订单实际接收的数量。

`COMPLETED` 只表示订单商品已交齐；结算是否成功必须读取 `settlement().settled()`。结算数据包括方式、税前/税后金额、税额、声望奖励、结账结果及银行操作结果。本次改造只公开现有结果，不新增失败重试。`message()` 保留预制提示以便直接展示，业务逻辑应读取状态和数值。

迁移：删除 `activeOrderDescriptions()`，改用 `activeOrders()` 并由界面格式化；`deliver(...)` 返回类型改为 `DeliveryResult`，纯展示调用改为 `deliver(...).message()`。这属于当前 API 3.0 重构的一部分，调用方需重新编译。新增能力标识 `shop.orders.snapshots` 和 `shop.delivery.results`。

验证：无界面 `verifyShopApi` 检查公开类型边界；`verifyDeliveryInteraction` 检查状态和银行结算结果映射。`src/verification/java/com/y271727uy/shopcore/core/consumer/OrderSnapshotGameChecks.java` 的 `run()` 需要已启动的 Minecraft/Forge 环境，用于物品副本和交付快照检查，未纳入无界面入口，本次尚未在游戏环境执行。
