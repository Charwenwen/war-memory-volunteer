<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth'
import AdminPanel from '../components/AdminPanel.vue'
import OrganizerPanel from '../components/OrganizerPanel.vue'
import VolunteerPanel from '../components/VolunteerPanel.vue'

const router = useRouter()
const auth = useAuth()

const role = computed(() => auth.state.user?.role || '')
const roleTitle = computed(() => ({
  ADMIN: '管理员审核台',
  ORGANIZER: '组织者协作中心',
  VOLUNTEER: '志愿者协作中心'
}[role.value] || '协作中心'))

const panelComponent = computed(() => ({
  ADMIN: AdminPanel,
  ORGANIZER: OrganizerPanel,
  VOLUNTEER: VolunteerPanel
}[role.value] || null))

onMounted(() => {
  if (!auth.isAuthenticated.value) {
    router.replace({ path: '/login', query: { redirect: '/dashboard' } })
  }
})
</script>

<template>
  <div class="dashboard-page">
    <section class="dashboard-hero">
      <div class="dashboard-shade" aria-hidden="true"></div>
      <div class="container dashboard-hero-inner">
        <div>
          <span class="catalog">Workspace · 协作中心</span>
          <h1>{{ roleTitle }}</h1>
          <p v-if="auth.state.user">
            当前账号：<strong>{{ auth.state.user.displayName }}</strong>
            <span>@{{ auth.state.user.username }}</span>
            <span class="role-chip">{{ roleTitle }}</span>
          </p>
        </div>
        <RouterLink class="btn btn-outline" to="/">← 返回首页</RouterLink>
      </div>
    </section>

    <section v-if="auth.state.user && panelComponent" class="section section-dark dashboard-body">
      <div class="container">
        <component :is="panelComponent" />
      </div>
    </section>

    <section v-else class="section section-dark">
      <div class="container">
        <div class="empty-state">正在确认登录状态...</div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dashboard-page {
  min-height: 100vh;
  background: var(--dark);
}

.dashboard-hero {
  position: relative;
  min-height: 310px;
  padding: 132px 0 52px;
  overflow: hidden;
  background:
    radial-gradient(circle at 84% 14%, rgba(142, 16, 23, 0.52), transparent 32%),
    linear-gradient(135deg, #190607 0%, #3b070b 62%, #130405 100%);
  color: var(--lt);
}

.dashboard-hero::after {
  content: "";
  position: absolute;
  inset: 16px;
  border: 1px solid rgba(246, 237, 231, 0.11);
  pointer-events: none;
}

.dashboard-shade {
  position: absolute;
  inset: 0;
  opacity: 0.35;
  background-image:
    linear-gradient(90deg, rgba(246, 237, 231, 0.08) 1px, transparent 1px),
    linear-gradient(rgba(246, 237, 231, 0.05) 1px, transparent 1px);
  background-size: 8.333vw 100%, 100% 70px;
}

.dashboard-hero-inner {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
}

.dashboard-hero h1 {
  margin: 14px 0 14px;
  font-family: var(--display);
  font-size: clamp(40px, 5.5vw, 72px);
  line-height: 1.05;
  letter-spacing: -0.045em;
}

.dashboard-hero p {
  color: rgba(246, 237, 231, 0.66);
  font-size: 13px;
}

.dashboard-hero p strong {
  color: var(--lt);
}

.dashboard-hero p > span {
  margin-left: 8px;
  color: rgba(246, 237, 231, 0.46);
}

.dashboard-hero p .role-chip {
  display: inline-block;
  padding: 4px 8px;
  border: 1px solid rgba(241, 107, 102, 0.42);
  border-radius: 999px;
  color: #f39994;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.dashboard-body {
  padding-top: 46px;
}

@media (max-width: 720px) {
  .dashboard-hero {
    padding-top: 112px;
  }

  .dashboard-hero::after {
    inset: 10px;
  }

  .dashboard-hero-inner {
    display: block;
  }

  .dashboard-hero-inner > a {
    margin-top: 22px;
  }
}
</style>
