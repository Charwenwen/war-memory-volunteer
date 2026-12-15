<script setup>
defineEmits(['replay-opening'])
</script>

<template>
  <footer class="site-footer">
    <div class="container footer-grid">
      <div>
        <span class="footer-code">Memory · Peace · Volunteer</span>
        <h2>让史料可查，让记忆可续。</h2>
        <p>本平台将抗战历史教育、史实核验与志愿行动连接起来。活动图片与评语须经组织者审核后公开展示。</p>
      </div>
      <div class="footer-links">
        <div>
          <strong>历史专题</strong>
          <RouterLink to="/history">抗战历程</RouterLink>
          <RouterLink to="/nanjing">南京大屠杀</RouterLink>
          <RouterLink to="/victory">抗战胜利与日本投降</RouterLink>
        </div>
        <div>
          <strong>志愿行动</strong>
          <RouterLink to="/activities">志愿活动</RouterLink>
          <RouterLink to="/dashboard">协作中心</RouterLink>
          <RouterLink to="/register">注册志愿者 / 组织者</RouterLink>
        </div>
        <div>
          <strong>开场与工具</strong>
          <button type="button" @click="$emit('replay-opening')">重播开场动画</button>
          <RouterLink to="/login">管理员与成员登录</RouterLink>
        </div>
      </div>
    </div>
    <div class="container footer-bottom">
      <span>独立历史教育与志愿服务演示平台</span>
      <span>史料、图片与影像版权归原机构所有，页面注明来源。</span>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  padding: 70px 0 28px;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
  background:
    radial-gradient(circle at 12% 10%, rgba(142, 16, 23, 0.22), transparent 28%),
    #0e0506;
  color: rgba(246, 237, 231, 0.7);
}

.footer-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.2fr);
  gap: 64px;
  padding-bottom: 52px;
}

.footer-code {
  color: #e87872;
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.2em;
  text-transform: uppercase;
}

.footer-grid h2 {
  margin: 16px 0 15px;
  color: var(--lt);
  font-family: var(--display);
  font-size: clamp(30px, 3.7vw, 48px);
  line-height: 1.1;
  letter-spacing: -0.035em;
}

.footer-grid p {
  max-width: 560px;
  font-size: 13px;
  line-height: 1.8;
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 26px;
}

.footer-links > div {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.footer-links strong {
  margin-bottom: 5px;
  color: var(--lt);
  font-family: var(--util);
  font-size: 10px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.footer-links a,
.footer-links button {
  width: fit-content;
  padding: 0;
  border: 0;
  background: transparent;
  color: rgba(246, 237, 231, 0.66);
  font-size: 12px;
  text-align: left;
  transition: color 0.25s;
}

.footer-links a:hover,
.footer-links button:hover {
  color: #ff8c87;
}

.footer-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding-top: 22px;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
  color: rgba(246, 237, 231, 0.43);
  font-size: 10.5px;
}

@media (max-width: 860px) {
  .footer-grid {
    grid-template-columns: 1fr;
    gap: 40px;
  }

  .footer-links a,
  .footer-links button {
    display: inline-flex;
    align-items: center;
    min-height: 38px;
    padding: 4px 0;
  }
}

@media (max-width: 620px) {
  .site-footer {
    padding-top: 54px;
  }

  .footer-links {
    grid-template-columns: 1fr 1fr;
  }

  .footer-links a,
  .footer-links button {
    display: inline-flex;
    align-items: center;
    min-height: 38px;
    padding: 4px 0;
  }

  .footer-bottom {
    display: block;
  }

  .footer-bottom span {
    display: block;
    margin-top: 8px;
  }
}
</style>
