<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'

const emit = defineEmits(['replay-opening'])

const router = useRouter()
const auth = useAuth()
const openMenu = ref('')
const mobileOpen = ref(false)

const roleLabel = computed(() => ({
  ADMIN: '管理员',
  ORGANIZER: '组织者',
  VOLUNTEER: '志愿者'
}[auth.state.user?.role] || ''))

function toggleMenu(name) {
  openMenu.value = openMenu.value === name ? '' : name
}

function closeAll() {
  openMenu.value = ''
  mobileOpen.value = false
}

function replayOpening() {
  closeAll()
  emit('replay-opening')
}

async function logout() {
  await auth.logout()
  closeAll()
  router.push('/')
}

function onDocumentClick(event) {
  if (!event.target.closest('.nav-item') && !event.target.closest('.mobile-menu-btn') && !event.target.closest('.mobile-drawer')) {
    closeAll()
  }
}

function onKeydown(event) {
  if (event.key === 'Escape') closeAll()
}

onMounted(() => {
  document.addEventListener('click', onDocumentClick)
  document.addEventListener('keydown', onKeydown)
  auth.refresh()
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onDocumentClick)
  document.removeEventListener('keydown', onKeydown)
})
</script>

<template>
  <header class="site-header">
    <div class="nav-shell">
      <RouterLink class="brand" to="/" @click="closeAll">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <rect x="2.5" y="2.5" width="19" height="19" rx="1" />
          <path d="M7 8h10M7 12h10M7 16h6" />
        </svg>
        <span>抗战记忆</span>
      </RouterLink>

      <nav class="nav-links" aria-label="主导航">
        <div class="nav-item" :class="{ open: openMenu === 'history' }">
          <button
            class="nav-trigger"
            type="button"
            :aria-expanded="openMenu === 'history'"
            aria-controls="history-menu"
            @click.stop="toggleMenu('history')"
          >
            抗战历程
            <svg viewBox="0 0 12 8" aria-hidden="true"><path d="M1 1.5 6 6.5l5-5" /></svg>
          </button>
          <div id="history-menu" class="nav-dropdown">
            <div class="dropdown-lead">
              <span>Archive 1931—1945</span>
              <strong>十四年，不能忘却的坐标</strong>
              <p>从九一八事变到日本投降，沿关键节点阅读抗战历史。</p>
            </div>
            <div class="dropdown-links">
              <RouterLink to="/history#mukden" @click="closeAll"><small>1931</small><strong>九一八事变</strong></RouterLink>
              <RouterLink to="/history#jan28" @click="closeAll"><small>1932</small><strong>一·二八事变</strong></RouterLink>
              <RouterLink to="/history#dec9" @click="closeAll"><small>1935</small><strong>一二·九运动</strong></RouterLink>
              <RouterLink to="/nanjing" @click="closeAll"><small>1937.12.13</small><strong>南京大屠杀</strong></RouterLink>
              <RouterLink to="/victory" @click="closeAll"><small>1945</small><strong>抗战胜利与日本投降</strong></RouterLink>
              <RouterLink to="/history" @click="closeAll"><small>全部</small><strong>查看十三个历史节点</strong></RouterLink>
            </div>
          </div>
        </div>

        <div class="nav-item" :class="{ open: openMenu === 'people' }">
          <button
            class="nav-trigger"
            type="button"
            :aria-expanded="openMenu === 'people'"
            aria-controls="people-menu"
            @click.stop="toggleMenu('people')"
          >
            人物与史料
            <svg viewBox="0 0 12 8" aria-hidden="true"><path d="M1 1.5 6 6.5l5-5" /></svg>
          </button>
          <div id="people-menu" class="nav-dropdown">
            <div class="dropdown-lead">
              <span>Witness · Record · Remember</span>
              <strong>他们让真相抵达世界</strong>
              <p>写作者、见证者与守护者，把个人记录汇入人类共同记忆。</p>
            </div>
            <div class="dropdown-links">
              <RouterLink to="/nanjing#iris-chang" @click="closeAll"><small>1968—2004</small><strong>张纯如 Iris Chang</strong></RouterLink>
              <RouterLink to="/nanjing#john-rabe" @click="closeAll"><small>1882—1950</small><strong>约翰·拉贝 John Rabe</strong></RouterLink>
              <RouterLink to="/nanjing#john-magee" @click="closeAll"><small>1884—1953</small><strong>约翰·马吉 John Magee</strong></RouterLink>
              <RouterLink to="/nanjing#minnie-vautrin" @click="closeAll"><small>1886—1941</small><strong>明妮·魏特琳</strong></RouterLink>
              <RouterLink to="/nanjing#cheng-ruifang" @click="closeAll"><small>1937</small><strong>程瑞芳：84天日记</strong></RouterLink>
              <RouterLink to="/history#sources" @click="closeAll"><small>Sources</small><strong>史料索引与播放器</strong></RouterLink>
            </div>
          </div>
        </div>

        <RouterLink class="nav-link" to="/activities" @click="closeAll">志愿活动</RouterLink>
        <RouterLink class="nav-link" to="/victory" @click="closeAll">胜利专题</RouterLink>
      </nav>

      <div class="nav-actions">
        <button class="opening-button" type="button" title="重播开场动画" @click="replayOpening">
          <span aria-hidden="true">▶</span>
          开场
        </button>
        <template v-if="auth.isAuthenticated.value">
          <RouterLink class="user-chip" to="/dashboard" @click="closeAll">
            <span>{{ auth.state.user.displayName }}</span>
            <small>{{ roleLabel }}</small>
          </RouterLink>
          <button class="logout-button" type="button" @click="logout">退出</button>
        </template>
        <template v-else>
          <RouterLink class="nav-text-link" to="/login" @click="closeAll">登录</RouterLink>
          <RouterLink class="nav-cta" to="/register" @click="closeAll">注册志愿者</RouterLink>
        </template>
      </div>

      <button
        class="mobile-menu-btn"
        type="button"
        :aria-expanded="mobileOpen"
        aria-controls="mobile-drawer"
        @click.stop="mobileOpen = !mobileOpen"
      >
        {{ mobileOpen ? '关闭' : '目录' }}
      </button>
    </div>

    <div id="mobile-drawer" class="mobile-drawer" :class="{ open: mobileOpen }" :aria-hidden="!mobileOpen">
      <div class="mobile-drawer-head">
        <span>Index / 目录</span>
        <button type="button" aria-label="关闭目录" @click="closeAll">×</button>
      </div>
      <div class="mobile-grid">
        <div>
          <span class="mobile-label">抗战历程</span>
          <RouterLink to="/" @click="closeAll">首页</RouterLink>
          <RouterLink to="/history" @click="closeAll">十三个历史节点</RouterLink>
          <RouterLink to="/nanjing" @click="closeAll">南京大屠杀</RouterLink>
          <RouterLink to="/victory" @click="closeAll">抗战胜利</RouterLink>
        </div>
        <div>
          <span class="mobile-label">和平行动</span>
          <RouterLink to="/activities" @click="closeAll">志愿活动</RouterLink>
          <RouterLink v-if="auth.isAuthenticated.value" to="/dashboard" @click="closeAll">协作中心</RouterLink>
          <RouterLink v-else to="/login" @click="closeAll">登录</RouterLink>
          <RouterLink v-if="!auth.isAuthenticated.value" to="/register" @click="closeAll">注册账号</RouterLink>
          <button class="mobile-link-button" type="button" @click="replayOpening">重播开场动画</button>
        </div>
      </div>
      <div v-if="auth.isAuthenticated.value" class="mobile-account">
        <div>
          <strong>{{ auth.state.user.displayName }}</strong>
          <span>@{{ auth.state.user.username }} · {{ roleLabel }}</span>
        </div>
        <div class="mobile-account-actions">
          <RouterLink to="/dashboard" @click="closeAll">协作中心</RouterLink>
          <button type="button" @click="logout">退出登录</button>
        </div>
      </div>
      <RouterLink class="mobile-cta" to="/activities" @click="closeAll">查看正在开展的志愿活动 <span>↗</span></RouterLink>
    </div>
  </header>
</template>

<style scoped>
.site-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 90;
  padding: 16px 0 0;
  pointer-events: none;
}

.nav-shell {
  display: flex;
  align-items: center;
  gap: 8px;
  width: min(1380px, calc(100% - 28px));
  margin: 0 auto;
  padding: 6px 7px 6px 14px;
  border: 1px solid rgba(246, 237, 231, 0.14);
  border-radius: 999px;
  background: rgba(22, 6, 9, 0.94);
  box-shadow: 0 18px 55px rgba(0, 0, 0, 0.3);
  color: var(--lt);
  font-size: 12.5px;
  pointer-events: auto;
  backdrop-filter: blur(18px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: none;
  font-weight: 700;
  letter-spacing: 0.05em;
}

.brand svg {
  width: 21px;
  height: 21px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.45;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-left: 8px;
}

.nav-item {
  position: relative;
}

.nav-trigger,
.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 11px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: inherit;
  font-size: inherit;
  opacity: 0.84;
  white-space: nowrap;
  transition: opacity 0.25s, background 0.25s;
}

.nav-trigger svg {
  width: 9px;
  height: 6px;
  fill: none;
  stroke: currentColor;
  stroke-width: 1.5;
  stroke-linecap: round;
  stroke-linejoin: round;
  transition: transform 0.25s;
}

.nav-item:hover .nav-trigger,
.nav-item.open .nav-trigger,
.nav-item:focus-within .nav-trigger,
.nav-link:hover,
.nav-link.router-link-active {
  opacity: 1;
  background: rgba(246, 237, 231, 0.08);
}

.nav-item:hover .nav-trigger svg,
.nav-item.open .nav-trigger svg,
.nav-item:focus-within .nav-trigger svg {
  transform: rotate(180deg);
}

.nav-dropdown {
  position: absolute;
  top: calc(100% + 17px);
  left: -8px;
  display: grid;
  grid-template-columns: 215px 1fr;
  gap: 10px;
  width: min(670px, calc(100vw - 28px));
  max-height: calc(100dvh - 92px);
  padding: 12px;
  overflow-x: hidden;
  overflow-y: auto;
  overscroll-behavior: contain;
  border: 1px solid rgba(246, 237, 231, 0.14);
  border-radius: 16px;
  background: rgba(19, 5, 8, 0.985);
  box-shadow: 0 28px 90px rgba(0, 0, 0, 0.48);
  opacity: 0;
  visibility: hidden;
  pointer-events: none;
  transform: translateY(10px);
  transition: opacity 0.24s, transform 0.3s var(--ease), visibility 0.24s;
  white-space: normal;
  scrollbar-width: thin;
  scrollbar-color: rgba(232, 111, 106, 0.55) transparent;
  backdrop-filter: blur(18px);
}

.nav-dropdown::before {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  top: -20px;
  height: 20px;
}

.nav-item:hover .nav-dropdown,
.nav-item.open .nav-dropdown,
.nav-item:focus-within .nav-dropdown {
  opacity: 1;
  visibility: visible;
  pointer-events: auto;
  transform: translateY(0);
}

.dropdown-lead {
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  min-height: 242px;
  padding: 20px;
  border-radius: 10px;
  background:
    radial-gradient(circle at 88% 10%, rgba(255, 153, 147, 0.26), transparent 35%),
    linear-gradient(145deg, #911118, #360609);
}

.dropdown-lead span {
  color: rgba(255, 226, 220, 0.62);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.17em;
  text-transform: uppercase;
}

.dropdown-lead strong {
  margin: 14px 0 10px;
  font-family: var(--display);
  font-size: 22px;
  line-height: 1.38;
  overflow-wrap: anywhere;
}

.dropdown-lead p {
  color: rgba(246, 237, 231, 0.68);
  font-size: 12px;
  line-height: 1.68;
}

.dropdown-links {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 4px;
}

.dropdown-links a {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6px;
  min-height: 76px;
  padding: 10px 12px;
  border: 1px solid transparent;
  border-radius: 8px;
  transition: background 0.25s, border-color 0.25s, transform 0.25s;
}

.dropdown-links a:hover {
  background: rgba(142, 16, 23, 0.22);
  border-color: rgba(232, 94, 91, 0.28);
  transform: translateX(3px);
}

.dropdown-links small {
  color: #e87872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.dropdown-links strong {
  font-family: var(--display);
  font-size: 14px;
  line-height: 1.35;
  overflow-wrap: anywhere;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-left: auto;
}

.opening-button,
.logout-button,
.nav-text-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 9px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: rgba(246, 237, 231, 0.72);
  font-size: 11.5px;
  white-space: nowrap;
  transition: color 0.25s, background 0.25s;
}

.opening-button:hover,
.logout-button:hover,
.nav-text-link:hover {
  color: #fff;
  background: rgba(246, 237, 231, 0.08);
}

.opening-button span {
  color: #f06c67;
  font-size: 9px;
}

.nav-cta,
.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-left: 3px;
  padding: 8px 13px;
  border-radius: 999px;
  background: var(--lt);
  color: var(--ink);
  font-weight: 650;
  white-space: nowrap;
}

.user-chip {
  flex-direction: column;
  align-items: flex-start;
  gap: 0;
  line-height: 1.2;
}

.user-chip small {
  color: rgba(27, 16, 17, 0.56);
  font-family: var(--util);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.mobile-menu-btn {
  display: none;
}

.mobile-drawer {
  display: none;
}

@media (max-width: 1120px) {
  .nav-shell {
    font-size: 11.5px;
  }

  .nav-links {
    display: none;
  }

  .nav-actions {
    margin-left: auto;
  }

  .opening-button,
  .logout-button,
  .nav-text-link,
  .nav-cta,
  .user-chip {
    display: none;
  }

  .mobile-menu-btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    margin-left: auto;
    min-width: 60px;
    min-height: 42px;
    padding: 10px 16px;
    border: 0;
    border-radius: 999px;
    background: var(--lt);
    color: var(--ink);
    font-size: 11.5px;
    font-weight: 700;
  }

  .mobile-drawer {
    position: fixed;
    top: 68px;
    left: 14px;
    right: 14px;
    z-index: 89;
    display: block;
    max-height: calc(100dvh - 82px);
    padding: 17px;
    overflow-y: auto;
    overscroll-behavior: contain;
    border: 1px solid rgba(246, 237, 231, 0.14);
    border-radius: 16px;
    background: rgba(19, 5, 8, 0.985);
    box-shadow: 0 28px 70px rgba(0, 0, 0, 0.5);
    color: var(--lt);
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
    transform: translateY(-8px);
    transition: opacity 0.25s, transform 0.3s var(--ease), visibility 0.25s;
    backdrop-filter: blur(18px);
    -webkit-overflow-scrolling: touch;
  }

  .mobile-drawer.open {
    opacity: 1;
    visibility: visible;
    pointer-events: auto;
    transform: none;
  }

  .mobile-drawer-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(246, 237, 231, 0.12);
    color: rgba(246, 237, 231, 0.55);
    font-family: var(--util);
    font-size: 9.5px;
    font-weight: 700;
    letter-spacing: 0.17em;
    text-transform: uppercase;
  }

  .mobile-drawer-head button {
    width: 40px;
    height: 40px;
    border: 1px solid rgba(246, 237, 231, 0.2);
    border-radius: 50%;
    background: transparent;
    color: var(--lt);
    font-size: 18px;
    line-height: 1;
  }

  .mobile-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
    padding: 16px 0;
  }

  .mobile-grid > div {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .mobile-label {
    margin-bottom: 6px;
    color: #e97872;
    font-family: var(--util);
    font-size: 9px;
    font-weight: 700;
    letter-spacing: 0.15em;
    text-transform: uppercase;
  }

  .mobile-grid a {
    display: flex;
    align-items: center;
    min-height: 42px;
    padding: 9px 0;
    border-bottom: 1px solid rgba(246, 237, 231, 0.09);
    font-family: var(--display);
    font-size: 15px;
    font-weight: 650;
  }

  .mobile-link-button {
    display: flex;
    align-items: center;
    min-height: 42px;
    padding: 9px 0;
    border: 0;
    border-bottom: 1px solid rgba(246, 237, 231, 0.09);
    background: transparent;
    color: #f2918c;
    font-family: var(--display);
    font-size: 15px;
    font-weight: 650;
    text-align: left;
  }

  .mobile-account {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 14px;
    margin: 2px 0 14px;
    padding: 12px;
    border: 1px solid rgba(246, 237, 231, 0.12);
    border-radius: 9px;
    background: rgba(255, 255, 255, 0.04);
  }

  .mobile-account strong {
    display: block;
    font-family: var(--display);
    font-size: 15px;
  }

  .mobile-account span {
    display: block;
    margin-top: 3px;
    color: rgba(246, 237, 231, 0.47);
    font-family: var(--util);
    font-size: 9px;
  }

  .mobile-account-actions {
    display: flex;
    flex: none;
    flex-direction: column;
    gap: 5px;
    text-align: right;
  }

  .mobile-account-actions a,
  .mobile-account-actions button {
    min-height: 34px;
    padding: 7px 10px;
    border: 1px solid rgba(246, 237, 231, 0.18);
    border-radius: 7px;
    background: transparent;
    color: rgba(246, 237, 231, 0.78);
    font-size: 10.5px;
    font-weight: 650;
  }

  .mobile-account-actions button {
    color: #f49a95;
    border-color: rgba(235, 96, 92, 0.32);
  }

  .mobile-cta {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 44px;
    padding: 11px 13px;
    border-radius: 9px;
    background: linear-gradient(90deg, #961118, #58080d);
    font-size: 12px;
    font-weight: 650;
  }
}

@media (max-width: 520px) {
  .site-header {
    padding-top: 10px;
  }

  .nav-shell {
    width: calc(100% - 20px);
    padding-left: 11px;
  }

  .mobile-drawer {
    top: 62px;
    left: 10px;
    right: 10px;
    max-height: calc(100dvh - 74px);
  }
}
</style>
