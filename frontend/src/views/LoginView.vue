<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuth()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const success = ref('')

async function submit() {
  error.value = ''
  success.value = ''
  if (!username.value.trim() || !password.value) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    const user = await auth.login(username.value.trim(), password.value)
    success.value = `欢迎回来，${user.displayName}`
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.push(redirect)
  } catch (err) {
    error.value = err.message || '登录失败'
  } finally {
    loading.value = false
  }
}

function fillAdmin() {
  username.value = 'admin'
  password.value = '123'
}

onMounted(() => {
  if (auth.isAuthenticated.value) router.replace('/dashboard')
})
</script>

<template>
  <section class="auth-page">
    <div class="auth-bg" aria-hidden="true"></div>
    <div class="container auth-layout">
      <div class="auth-intro" v-reveal>
        <span class="catalog">Account Access · 协作入口</span>
        <h1>登录后，<br /><span>继续守护记忆。</span></h1>
        <p>志愿者可以报名参加活动并提交图片与评语；组织者可以申请活动并审核内容；管理员审核活动发布。</p>
        <div class="role-list">
          <div><strong>志愿者</strong><span>申请参加活动，活动期间上传图片与评语</span></div>
          <div><strong>组织者</strong><span>申请组织活动，审核报名与活动记录</span></div>
          <div><strong>管理员</strong><span>管理员账号 admin / 密码 123，审核活动申请</span></div>
        </div>
      </div>

      <div class="auth-card" v-reveal="100">
        <span class="card-code">Sign In</span>
        <h2>账号登录</h2>
        <p>登录后进入与你的身份对应的协作中心。</p>
        <form @submit.prevent="submit">
          <div class="field">
            <label for="login-username">用户名</label>
            <input id="login-username" v-model="username" autocomplete="username" placeholder="请输入用户名" />
          </div>
          <div class="field">
            <label for="login-password">密码</label>
            <input id="login-password" v-model="password" type="password" autocomplete="current-password" placeholder="请输入密码" />
          </div>
          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <div v-if="success" class="alert alert-success">{{ success }}</div>
          <button class="btn btn-primary full-width" type="submit" :disabled="loading">
            {{ loading ? '正在登录...' : '登录' }}
          </button>
        </form>

        <div class="demo-box">
          <div>
            <span>管理员演示入口</span>
            <strong>admin / 123</strong>
          </div>
          <button class="btn btn-outline btn-small" type="button" @click="fillAdmin">填入管理员账号</button>
        </div>
        <p class="demo-tip">演示组织者：organizer_demo / 123456；演示志愿者：volunteer_demo / 123456。</p>
        <div class="auth-switch">
          还没有账号？
          <RouterLink to="/register">注册志愿者或组织者</RouterLink>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  padding: 130px 0 80px;
  overflow: hidden;
  background:
    radial-gradient(circle at 14% 18%, rgba(142, 16, 23, 0.35), transparent 32%),
    linear-gradient(135deg, #170506, #0d0304 65%);
  color: var(--lt);
}

.auth-bg {
  position: absolute;
  inset: 16px;
  border: 1px solid rgba(246, 237, 231, 0.11);
  pointer-events: none;
}

.auth-layout {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(340px, 0.72fr);
  gap: 80px;
  align-items: center;
}

.auth-intro h1 {
  margin: 18px 0 20px;
  font-family: var(--display);
  font-size: clamp(48px, 6vw, 88px);
  line-height: 1;
  letter-spacing: -0.05em;
}

.auth-intro h1 span {
  color: #ff6c67;
}

.auth-intro > p {
  max-width: 600px;
  color: rgba(246, 237, 231, 0.7);
  font-size: 14.5px;
  line-height: 1.85;
}

.role-list {
  display: grid;
  gap: 8px;
  margin-top: 30px;
}

.role-list div {
  display: grid;
  grid-template-columns: 90px 1fr;
  gap: 15px;
  padding: 12px 14px;
  border: 1px solid rgba(246, 237, 231, 0.11);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
}

.role-list strong {
  color: #ef7c76;
  font-family: var(--display);
  font-size: 14px;
}

.role-list span {
  color: rgba(246, 237, 231, 0.62);
  font-size: 12px;
  line-height: 1.55;
}

.auth-card {
  padding: clamp(25px, 4vw, 38px);
  border: 1px solid rgba(246, 237, 231, 0.17);
  border-radius: 14px;
  background: rgba(22, 6, 9, 0.88);
  box-shadow: 0 30px 90px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(18px);
}

.card-code {
  color: #ee7b76;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.17em;
  text-transform: uppercase;
}

.auth-card h2 {
  margin: 9px 0 7px;
  font-family: var(--display);
  font-size: 32px;
}

.auth-card > p {
  margin-bottom: 23px;
  color: rgba(246, 237, 231, 0.58);
  font-size: 12.5px;
  line-height: 1.65;
}

.auth-card form {
  display: grid;
  gap: 15px;
}

.full-width {
  width: 100%;
  margin-top: 5px;
}

.demo-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 22px;
  padding: 13px;
  border: 1px solid rgba(246, 237, 231, 0.12);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
}

.demo-box span {
  display: block;
  color: rgba(246, 237, 231, 0.48);
  font-size: 10px;
}

.demo-box strong {
  display: block;
  margin-top: 4px;
  color: #ffc5c0;
  font-family: var(--util);
  font-size: 14px;
}

.demo-tip {
  margin: 12px 0 0 !important;
  color: rgba(246, 237, 231, 0.42) !important;
  font-size: 10.5px !important;
}

.auth-switch {
  margin-top: 21px;
  padding-top: 17px;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
  color: rgba(246, 237, 231, 0.56);
  font-size: 12px;
}

.auth-switch a {
  margin-left: 5px;
  color: #f08b85;
  font-weight: 650;
}

@media (max-width: 900px) {
  .auth-layout {
    grid-template-columns: 1fr;
    gap: 45px;
  }
}

@media (max-width: 520px) {
  .auth-page {
    padding-top: 105px;
  }

  .auth-bg {
    inset: 9px;
  }

  .demo-box {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
