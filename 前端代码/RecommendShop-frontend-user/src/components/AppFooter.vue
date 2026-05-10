<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-main">
        <div class="footer-brand">
          <div>
            <h3>个性化推荐电商系统</h3>
            <p>聚合精选商品与智能推荐能力，打造更高效的线上购物体验。</p>
          </div>
        </div>

        <div class="footer-links">
          <div class="link-group">
            <h4>平台服务</h4>
            <ul>
              <li>正品保障</li>
              <li>极速响应</li>
              <li>售后无忧</li>
            </ul>
          </div>
          <div class="link-group">
            <h4>配送说明</h4>
            <ul>
              <li>满额包邮</li>
              <li>次日发货</li>
              <li>物流可追踪</li>
            </ul>
          </div>
          <div class="link-group">
            <h4>联系我们</h4>
            <ul>
              <li>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z" />
                </svg>
                400-168-8899
              </li>
              <li>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
                  <polyline points="22,6 12,13 2,6" />
                </svg>
                service@recommend-shop.com
              </li>
            </ul>
          </div>
        </div>
      </div>

      <div class="footer-bottom">
        <p>© 个性化推荐电商系统 · All Rights Reserved</p>
        <p class="tech-info">Vue 3 · Vite · Pinia</p>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: auto;
  color: #dce9ff;
  background: linear-gradient(180deg, #153b8d, #12306b 60%, #102858);
  padding: 40px 0 22px;
}

.footer-main {
  display: grid;
  grid-template-columns: 1.1fr 1.9fr;
  gap: 36px;
  padding-bottom: 28px;
  border-bottom: 1px solid rgba(220, 233, 255, 0.22);
}

.footer-brand {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.footer-brand h3 {
  font-size: 18px;
  color: #ffffff;
  margin-bottom: 7px;
}

.footer-brand p {
  font-size: 13px;
  color: rgba(220, 233, 255, 0.86);
  line-height: 1.65;
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

.link-group h4 {
  font-size: 14px;
  color: #ffffff;
  margin-bottom: 14px;
}

.link-group ul {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.link-group li {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  color: rgba(220, 233, 255, 0.86);
}

.link-group li svg {
  width: 14px;
  height: 14px;
}

.footer-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 18px;
  color: rgba(191, 211, 246, 0.9);
  font-size: 12px;
}

.tech-info {
  letter-spacing: 0.03em;
}

@media (max-width: 960px) {
  .footer-main {
    grid-template-columns: 1fr;
    gap: 28px;
  }
}

@media (max-width: 640px) {
  .footer-links {
    grid-template-columns: 1fr;
    gap: 18px;
  }

  .footer-bottom {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
