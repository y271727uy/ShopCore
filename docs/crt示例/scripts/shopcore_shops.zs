#loader shopcore
// ShopCore × CraftTweaker：注册店铺。
// 第一行声明了 shopcore 加载器的脚本会在方块注册阶段运行，所以能注册方块；改完要重启游戏，/reload 不会重跑。
// 注意：注释里也不要写那条加载器指令的原文，CraftTweaker 会把它当成第二个加载器。
// 这里还没有物品注册，物品一律写字符串 ID，不要用 <item:...> 这类尖括号。

import mods.shopcore.Shops;

// 小吃摊：直线排队、白天营业，ID 不写命名空间时是 shopcore:snack_stand
Shops.linearQueue("snack_stand")
    .name("小吃摊")                          // 方块、物品、日报都用这个名字，不用写语言文件
    .model("minecraft:block/barrel")         // 方块模型，会跟着店铺朝向旋转；不写就用测试店铺的模型
    .accept("minecraft:bread", 5, 1, 2)      // 物品, 基础价, 附加价, 每卖出一个加的声望
    .accept("minecraft:cookie", 2)           // 物品, 价格
    .accept("minecraft:baked_potato", 4)
    .villagers()                             // 顾客：原版村民（默认就是）
    .openingHours("DAY")                     // "ALL_DAY" / "DAY" / "NIGHT"
    .minimumListings(1)                      // 至少录入 1 个菜单项才能开店
    .requireNonSauce(1)                      // 不能只卖调料
    .register();

// 会自动得到：shopcore:snack_stand（方块和物品）、shopcore:snack_stand_daily（日报），都在 ShopCore 的创造标签页里。

// 其他可选设置（写在 .register() 之前）：
//   .texture("minecraft:block/barrel_side")   方块做成六面同一贴图的整块，代替 .model(...)
//   .sound("stone")                           方块声音："wood"（默认）/ "stone" / "gravel" / "grass" / "sand" / "crop" / "glass" / "none"
//   .hardness(3.5)                            挖掘硬度，默认 2
//   .easyNpc("humanoid", "zombie_villager")   顾客：Easy NPC（"humanoid" / "zombie" / "skeleton" / "zombie_villager"）
//   .touhouLittleMaid()                       顾客：车万女仆
//   .requireListings(2)                       另加一条：至少 2 个菜单项
//   .requireListingsWithout(1, "forge:drinks") 另加一条：至少 1 个菜单项不在这个物品标签里
//   .debugDeliveryMessages(true)              每次交付在聊天栏打一行调试信息（默认关）
// 直线排队（linearQueue）专用：
//   .serviceSlots(2)   同时接待几位    .spawnX(12)   顾客出现的位置    .exitX(-10)   离开时走到的位置
//   .lineZ(1.5)        队伍离柜台多远  .queueSpacing(1.5) 排队间距      .moveSpeed(1)  走路速度
// 柜台排队（counterQueue）专用：
//   .queueLength(5)    柜台后面排几位（默认 3）
// 节点图编辑器（/shopcore graph）的「导出 CraftTweaker 脚本」写出来的就是这种格式。
