<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'

const router = useRouter()
const auth = useAuth()
const role = ref('VOLUNTEER')
const username = ref('')
const displayName = ref('')
const contact = ref('')
const password = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  if (!username.value.trim() || !displayName.value.trim() || !password.value) {
    error.value = '请完整填写用户名、显示名称和密码'
    return
  }
  if (password.value.length < 3) {
    error.value = '密码至少需要 3 位'
    return
  }
  if (password.value !== confirmPassword.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  loading.value = true
  try {
    await auth.register({
      username: username.value.trim(),
      password: password.value,
      displayName: displayName.value.trim(),
      contact: contact.value.trim(),
      role: role.value
    })
    router.push('/dashboard')
  } catch (err) {
    error.value = err.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="register-page">
    <div class="register-bg" aria-hidden="true"></div>
    <div class="container register-layout">
      <div class="register-intro" v-reveal>
        <span class="catalog">Join The Action · 注册账号</span>
        <h1>选择你的角色，<br /><span>加入和平行动。</span></h1>
        <p>志愿者与组织者账号均可在页面内注册。管理员账号由系统预置，不开放自助注册。</p>
        <div class="role-explain">
          <article :class="{ active: role === 'VOLUNTEER' }">
            <span>01 / Volunteer</span>
            <h3>志愿者账号</h3>
            <p>浏览已审核活动、提交报名；报名通过后，在活动进行期间上传图片与评语，交由组织者审核。</p>
          </article>
          <article :class="{ active: role === 'ORGANIZER' }">
            <span>02 / Organizer</span>
            <h3>组织者账号</h3>
            <p>提交志愿活动申请，经管理员审核发布后，审核志愿者报名与活动记录。</p>
          </article>
        </div>
      </div>

      <div class="register-card" v-reveal="100">
        <span class="card-code">Create Account</span>
        <h2>注册新账号</h2>
        <form @submit.prevent="submit">
          <div class="role-tabs" role="group" aria-label="选择账号角色">
            <button type="button" :class="{ active: role === 'VOLUNTEER' }" @click="role = 'VOLUNTEER'">
              <span>志愿者</span>
              <small>报名与上传记录</small>
            </button>
            <button type="button" :class="{ active: role === 'ORGANIZER' }" @click="role = 'ORGANIZER'">
              <span>组织者</span>
              <small>申请活动与审核</small>
            </button>
          </div>

          <div class="field">
            <label for="register-username">用户名</label>
            <input id="register-username" v-model="username" autocomplete="username" maxlength="32" placeholder="3—32 位文字、数字、下划线或短横线" />
          </div>
          <div class="field">
            <label for="register-name">{{ role === 'ORGANIZER' ? '组织名称' : '志愿者姓名 / 昵称' }}</label>
            <input id="register-name" v-model="displayName" maxlength="60" :placeholder="role === 'ORGANIZER' ? '例如：和平记忆志愿服务中心' : '例如：青年志愿者小林'" />
          </div>
          <div class="field">
            <label for="register-contact">联系方式（可选）</label>
            <input id="register-contact" v-model="contact" maxlength="120" placeholder="邮箱、电话或其他联系方式" />
          </div>
          <div class="password-row">
            <div class="field">
              <label for="register-password">密码</label>
              <input id="register-password" v-model="password" type="password" autocomplete="new-password" placeholder="至少 3 位" />
            </div>
            <div class="field">
              <label for="register-confirm">确认密码</label>
              <input id="register-confirm" v-model="confirmPassword" type="password" autocomplete="new-password" placeholder="再次输入密码" />
            </div>
          </div>

          <div v-if="error" class="alert alert-error">{{ error }}</div>
          <button class="btn btn-primary full-width" type="submit" :disabled="loading">
            {{ loading ? '正在创建账号...' : `注册为${role === 'ORGANIZER' ? '组织者' : '志愿者'}` }}
          </button>
        </form>
        <div class="auth-switch">
          已有账号？
          <RouterLink to="/login">返回登录</RouterLink>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.register-page {
  position: relative;
  min-height: 100vh;
  padding: 126px 0 80px;
  overflow: hidden;
  background:
    radial-gradient(circle at 12% 14%, rgba(142, 16, 23, 0.34), transparent 30%),
    linear-gradient(135deg, #170506, #0d0304 65%);
  color: var(--lt);
}

.register-bg {
  position: absolute;
  inset: 16px;
  border: 1px solid rgba(246, 237, 231, 0.11);
  pointer-events: none;
}

.register-layout {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 0.78fr);
  gap: 68px;
  align-items: start;
}

.register-intro h1 {
  margin: 18px 0 20px;
  font-family: var(--display);
  font-size: clamp(46px, 5.8vw, 82px);
  line-height: 1.02;
  letter-spacing: -0.05em;
}

.register-intro h1 span {
  color: #ff6c67;
}

.register-intro > p {
  max-width: 610px;
  color: rgba(246, 237, 231, 0.68);
  font-size: 14px;
  line-height: 1.82;
}

.role-explain {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 32px;
}

.role-explain article {
  padding: 20px;
  border: 1px solid rgba(246, 237, 231, 0.12);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.035);
  opacity: 0.72;
  transition: opacity 0.25s, border-color 0.25s, transform 0.25s, background 0.25s;
}

.role-explain article.active {
  opacity: 1;
  border-color: rgba(240, 102, 98, 0.48);
  background: rgba(142, 16, 23, 0.24);
  transform: translateY(-3px);
}

.role-explain span {
  color: #e97872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.role-explain h3 {
  margin: 17px 0 9px;
  font-family: var(--display);
  font-size: 21px;
}

.role-explain p {
  color: rgba(246, 237, 231, 0.6);
  font-size: 12px;
  line-height: 1.7;
}

.register-card {
  padding: clamp(25px, 3.8vw, 38px);
  border: 1px solid rgba(246, 237, 231, 0.17);
  border-radius: 14px;
  background: rgba(22, 6, 9, 0.9);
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

.register-card h2 {
  margin: 9px 0 22px;
  font-family: var(--display);
  font-size: 31px;
}

.register-card form {
  display: grid;
  gap: 14px;
}

.role-tabs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-bottom: 4px;
}

.role-tabs button {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px;
  border: 1px solid rgba(246, 237, 231, 0.13);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.035);
  color: rgba(246, 237, 231, 0.68);
  text-align: left;
}

.role-tabs button.active {
  border-color: rgba(240, 102, 98, 0.55);
  background: rgba(142, 16, 23, 0.26);
  color: var(--lt);
}

.role-tabs span {
  font-family: var(--display);
  font-size: 16px;
  font-weight: 700;
}

.role-tabs small {
  color: rgba(246, 237, 231, 0.46);
  font-size: 10px;
}

.password-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.full-width {
  width: 100%;
  margin-top: 5px;
}

.auth-switch {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
  color: rgba(246, 237, 231, 0.55);
  font-size: 12px;
}

.auth-switch a {
  margin-left: 5px;
  color: #f08b85;
  font-weight: 650;
}

@media (max-width: 940px) {
  .register-layout {
    grid-template-columns: 1fr;
    gap: 42px;
  }
}

@media (max-width: 540px) {
  .register-page {
    padding-top: 105px;
  }

  .register-bg {
    inset: 9px;
  }

  .role-explain,
  .password-row {
    grid-template-columns: 1fr;
  }
}
</style>
