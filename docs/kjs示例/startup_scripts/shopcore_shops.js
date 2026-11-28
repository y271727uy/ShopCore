StartupEvents.registry('block', event => {

  // 水果摊：直线排队、白天营业
  event.create('fruit_stall', 'shopcore:shop')
    .displayName('水果摊')                        // 方块名，同时也是店铺名（日报标题“水果摊日报”）
    .textureAll('minecraft:block/barrel_side')
    .woodSoundType()
    .hardness(2)
    .shop(
      // 店铺定义 ID 和方块 ID 保持一致，日报统计按这个 ID 归类
      ShopPresets.linearQueue('kubejs:fruit_stall',
          // 顾客接受的商品：玩家在店里的菜单界面里录入，只能录这些。
          // add(物品或标签, 价格) 或 add(物品或标签, 基础价, 附加价, 声望值)
          AcceptedItems.priced()
            .add('minecraft:apple', 4, 0, 1)          // 每卖出 1 个苹果，店铺声望 +1
            .add('minecraft:sweet_berries', 3)
            .add('minecraft:melon_slice', 2)
            .build())
        .withConsumerSource(ConsumerSources.villager())   // 顾客：原版村民
        .withOpeningHours(OpeningHours.DAY)               // ALL_DAY / DAY / NIGHT
        .withMinimumListings(1)                           // 至少录入 1 个菜单项才能开店
        .withoutDebugDeliveryMessages()                   // 关掉每次交付的调试聊天消息
    )
})

// 店铺还会自动注册：
//   - 同 ID 的方块实体类型
//   - 日报物品 <id>_daily（kubejs:fruit_stall_daily）
