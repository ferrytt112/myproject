<template>
  <div class="page">
    <div class="container">
      <section class="card about">
        <h1>关于个性化推荐电商系统</h1>
        <p>
          个性化推荐电商系统面向通用零售场景，覆盖数码、家居、个护、运动与出行等多类目商品，
          通过行为数据分析提供更加准确的商品推荐与购物路径。
        </p>

        <div class="features">
          <div class="feature">
            <h3>多类目供给</h3>
            <p>统一商品管理与分类体系，支持持续扩展。</p>
          </div>
          <div class="feature">
            <h3>智能推荐</h3>
            <p>结合浏览、收藏、加购和下单行为进行个性化排序。</p>
          </div>
          <div class="feature">
            <h3>全链路服务</h3>
            <p>从下单支付到物流追踪与评价反馈，流程完整闭环。</p>
          </div>
        </div>

        <div class="notice">
          <h4>说明</h4>
          <p>支付、库存、订单状态与推荐结果均以接口实时数据为准。</p>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.about {
  padding: 24px;
  display: grid;
  gap: 16px;
}

.about h1 {
  font-size: 28px;
  line-height: 1.3;
}

.about p {
  color: var(--color-text-secondary);
}

.features {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.feature {
  padding: 14px;
  border-radius: 12px;
  border: 1px solid var(--color-border);
  background: var(--color-surface);
}

.feature h3 {
  font-size: 15px;
  margin-bottom: 6px;
}

.feature p {
  font-size: 13px;
  color: var(--color-muted);
}

.notice {
  padding: 14px;
  border-radius: 12px;
  background: var(--color-primary-50);
  border: 1px solid var(--color-primary-100);
}

.notice h4 {
  font-size: 14px;
  margin-bottom: 5px;
}

.notice p {
  font-size: 13px;
  color: var(--color-text-secondary);
}

@media (max-width: 860px) {
  .features {
    grid-template-columns: 1fr;
  }
}
</style>
