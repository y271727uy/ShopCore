
// 开店 / 关店
ShopCoreEvents.shopOpened(e => {
  console.info(`[ShopCore] ${e.shopId} 开门营业 @ ${e.pos}`)
})

ShopCoreEvents.shopClosed(e => {
  // reason: PLAYER（营业请求被关掉） / AUTOMATIC（营业时间结束或开店规则不满足） / REMOVED（营业中被拆）
  console.info(`[ShopCore] ${e.shopId} 关门，原因 ${e.reason}`)
  if (e.reason == ShopClosedReason.AUTOMATIC) {
    console.info(`[ShopCore] ${e.shopId} 是自己打烊的`)
  }
})

// 订单
ShopCoreEvents.orderCreated(e => {
  // order 是 OrderSnapshot；每行有 requestedItem()、requestedCount()、deliveredCount()、unitPrice()
  let lines = []
  for (let line of e.order.lines()) {
    lines.push(`${line.requestedItem().id} x${line.requestedCount()} @${line.unitPrice()}`)
  }
  console.info(`[ShopCore] ${e.shopId} 新订单：${lines.join(', ')}`)
})

ShopCoreEvents.orderEnded(e => {
  // status: COMPLETED / EXPIRED / CANCELLED
  console.info(`[ShopCore] ${e.shopId} 订单结束：${e.status}`)

  // 示例：订单过期扣 1 点声望（取消注释即可启用）
  // if (e.status == OrderStatus.EXPIRED) ShopcoreShops.addReputation(e.shop, -1)
})

// 顾客
ShopCoreEvents.consumerArrived(e => {
  console.info(`[ShopCore] ${e.shopId} 来了一位顾客：${e.consumer.type}`)
})

ShopCoreEvents.consumerDeparting(e => {
  console.info(`[ShopCore] ${e.shopId} 一位顾客离开了`)
})

//  交付：顺便查今日营业统计和市场价
ShopCoreEvents.delivered(e => {
  let stats = ShopDailies.today(e.level, e.shopId)
  let bonus = SellingBinMarket.priceBonus(e.level, e.delivered.id)
  e.player.tell(`交付 ${e.delivered.id} x${e.count}，本店今日已售 ${stats.totalSold()}，市场加成 ${bonus}`)
})

// 声望
ShopCoreEvents.reputationChanged(e => {
  let reputation = Math.round(e.after * 10) / 10
  console.info(`[ShopCore] ${e.shopId} 声望 ${e.change > 0 ? '+' : ''}${e.change} → ${reputation}`)
})

// 出货箱结算
ShopCoreEvents.sellingBinSold(e => {
  if (e.boundAccount == null) {
    console.info(`[ShopCore] 出货箱 ${e.pos} 卖出 ${e.sold.id} x${e.sold.count}，产出放回箱内`)
  } else {
    // tax 是 TaxQuote：grossAmount() 税前、taxAmount() 税额、netAmount() 到账
    console.info(`[ShopCore] 出货箱 ${e.pos} 卖出 ${e.sold.id} x${e.sold.count}，到账 ${e.tax.netAmount()}（税 ${e.tax.taxAmount()}）`)
  }
})
