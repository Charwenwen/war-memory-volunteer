<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api, formatDateTime } from '../lib/api'

const activities = ref([])
const users = ref([])
const loading = ref(true)
const error = ref('')
const message = ref('')
const statusFilter = ref('')
const notes = reactive({})
const busyId = ref(null)

const counts = computed(() => ({
  total: activities.value.length,
  pending: activities.value.filter((item) => item.status === 'PENDING_ADMIN').length,
  approved: activities.value.filter((item) => item.status === 'APPROVED').length,
  rejected: activities.value.filter((item) => item.status === 'REJECTED').length
}))

function statusLabel(status) {
  return {
    PENDING_ADMIN: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELLED: '已取消'
  }[status] || status
}

function statusClass(status) {
  return {
    PENDING_ADMIN: 'status-pending',
    APPROVED: 'status-approved',
    REJECTED: 'status-rejected',
    CANCELLED: 'status-cancelled'
  }[status] || 'status-pending'
}

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const query = statusFilter.value ? `?status=${statusFilter.value}` : ''
    const [activityData, userData] = await Promise.all([
      api(`/api/admin/activities${query}`),
      api('/api/admin/users')
    ])
    activities.value = activityData
    users.value = userData
  } catch (err) {
    error.value = err.message || '数据读取失败'
  } finally {
    loading.value = false
  }
}

async function review(item, decision) {
  busyId.value = item.id
  message.value = ''
  error.value = ''
  try {
    await api(`/api/admin/activities/${item.id}`, {
      method: 'PATCH',
      body: { decision, note: notes[item.id] || '' }
    })
    message.value = `已${decision === 'APPROVED' ? '通过' : '驳回'}“${item.title}”`
    notes[item.id] = ''
    await loadData()
  } catch (err) {
    error.value = err.message || '审核失败'
  } finally {
    busyId.value = null
  }
}

onMounted(loadData)
</script>

<template>
  <div class="admin-panel">
    <div class="panel-top">
      <div>
        <span class="eyebrow">Admin Review · 管理员审核台</span>
        <h2>活动发布审核</h2>
        <p>组织者提交的活动只有在这里审核通过后，才会进入公开活动列表并允许志愿者报名。</p>
      </div>
      <div class="status-filter">
        <label for="admin-status-filter">活动状态</label>
        <select id="admin-status-filter" v-model="statusFilter" @change="loadData">
          <option value="">全部状态</option>
          <option value="PENDING_ADMIN">待管理员审核</option>
          <option value="APPROVED">已通过</option>
          <option value="REJECTED">已驳回</option>
          <option value="CANCELLED">已取消</option>
        </select>
      </div>
    </div>

    <div class="stat-row">
      <div><span>当前列表</span><strong>{{ counts.total }}</strong></div>
      <div><span>待审核</span><strong>{{ counts.pending }}</strong></div>
      <div><span>已通过</span><strong>{{ counts.approved }}</strong></div>
      <div><span>已驳回</span><strong>{{ counts.rejected }}</strong></div>
    </div>

    <div v-if="message" class="alert alert-success">{{ message }}</div>
    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="loading" class="empty-state">正在读取审核数据...</div>

    <div v-else class="admin-grid">
      <div class="activity-review-list">
        <div v-if="!activities.length" class="empty-state">当前筛选条件下没有活动。</div>
        <article v-for="item in activities" :key="item.id" class="review-card card-dark">
          <div class="review-head">
            <div>
              <span class="review-code">Activity #{{ item.id }} · {{ item.theme }}</span>
              <h3>{{ item.title }}</h3>
            </div>
            <span class="status-pill" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</span>
          </div>
          <p class="review-summary">{{ item.summary }}</p>
          <div class="review-meta">
            <span>组织者：{{ item.organizerName }}</span>
            <span>{{ formatDateTime(item.startAt) }} 至 {{ formatDateTime(item.endAt) }}</span>
            <span>{{ item.location }}</span>
          </div>
          <p v-if="item.adminNote" class="admin-note">审核意见：{{ item.adminNote }}</p>

          <div v-if="item.status === 'PENDING_ADMIN'" class="review-form">
            <div class="field">
              <label :for="`admin-note-${item.id}`">审核意见</label>
              <textarea
                :id="`admin-note-${item.id}`"
                v-model="notes[item.id]"
                rows="2"
                placeholder="填写通过或驳回说明（可选）"
              ></textarea>
            </div>
            <div class="review-actions">
              <button class="btn btn-primary btn-small" type="button" :disabled="busyId === item.id" @click="review(item, 'APPROVED')">
                通过并发布
              </button>
              <button class="btn btn-danger btn-small" type="button" :disabled="busyId === item.id" @click="review(item, 'REJECTED')">
                驳回申请
              </button>
            </div>
          </div>
        </article>
      </div>

      <aside class="users-panel card-dark">
        <span class="eyebrow">Registered Users</span>
        <h3>注册用户</h3>
        <div class="user-list">
          <div v-for="user in users" :key="user.id" class="user-row">
            <span class="user-avatar">{{ (user.displayName || user.username).slice(0, 1) }}</span>
            <div>
              <strong>{{ user.displayName }}</strong>
              <span>@{{ user.username }} · {{ user.role }}</span>
            </div>
            <small>{{ user.role }}</small>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.admin-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.panel-top {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 28px;
}

.panel-top h2 {
  margin: 10px 0 8px;
  font-family: var(--display);
  font-size: clamp(30px, 3.6vw, 44px);
}

.panel-top p {
  color: rgba(246, 237, 231, 0.62);
  font-size: 12.5px;
  line-height: 1.7;
}

.status-filter {
  display: flex;
  flex-direction: column;
  gap: 7px;
  min-width: 190px;
}

.status-filter label {
  color: rgba(246, 237, 231, 0.54);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.status-filter select {
  padding: 10px 12px;
  border: 1px solid rgba(246, 237, 231, 0.17);
  border-radius: 8px;
  background: #250a0e;
  color: var(--lt);
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  overflow: hidden;
  border: 1px solid rgba(220, 82, 80, 0.22);
  border-radius: 10px;
}

.stat-row div {
  padding: 18px 20px;
  border-left: 1px solid rgba(220, 82, 80, 0.18);
}

.stat-row div:first-child {
  border-left: 0;
}

.stat-row span {
  display: block;
  color: rgba(246, 237, 231, 0.48);
  font-size: 10px;
}

.stat-row strong {
  display: block;
  margin-top: 5px;
  color: #ed7772;
  font-family: var(--util);
  font-size: 27px;
}

.admin-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(260px, 0.55fr);
  gap: 18px;
  align-items: start;
}

.activity-review-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.review-card {
  padding: 24px;
}

.review-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
}

.review-code {
  color: #e87872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.review-head h3 {
  margin-top: 7px;
  font-family: var(--display);
  font-size: 25px;
  line-height: 1.3;
}

.review-summary {
  margin: 16px 0;
  color: rgba(246, 237, 231, 0.69);
  font-size: 12.5px;
  line-height: 1.75;
}

.review-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
  padding: 12px 0;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
  border-bottom: 1px solid rgba(246, 237, 231, 0.1);
  color: rgba(246, 237, 231, 0.5);
  font-size: 10.5px;
}

.admin-note {
  margin-top: 13px;
  color: rgba(246, 237, 231, 0.62);
  font-size: 11.5px;
}

.review-form {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 14px;
  align-items: end;
  margin-top: 18px;
}

.review-actions {
  display: flex;
  gap: 8px;
}

.users-panel {
  position: sticky;
  top: 100px;
  padding: 22px;
}

.users-panel h3 {
  margin: 9px 0 17px;
  font-family: var(--display);
  font-size: 24px;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 3px;
  max-height: 540px;
  overflow-y: auto;
}

.user-row {
  display: grid;
  grid-template-columns: 34px 1fr auto;
  gap: 10px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid rgba(246, 237, 231, 0.08);
}

.user-avatar {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(142, 16, 23, 0.5);
  color: #ffc2bd;
  font-family: var(--display);
  font-size: 14px;
}

.user-row strong {
  display: block;
  font-size: 12px;
}

.user-row div span {
  display: block;
  margin-top: 2px;
  color: rgba(246, 237, 231, 0.46);
  font-family: var(--util);
  font-size: 8.5px;
}

.user-row small {
  color: rgba(246, 237, 231, 0.38);
  font-family: var(--util);
  font-size: 8.5px;
}

@media (max-width: 920px) {
  .admin-grid {
    grid-template-columns: 1fr;
  }

  .users-panel {
    position: static;
  }

  .panel-top {
    display: block;
  }

  .status-filter {
    margin-top: 18px;
  }
}

@media (max-width: 650px) {
  .stat-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-row div:nth-child(3) {
    border-left: 0;
  }

  .stat-row div:nth-child(3),
  .stat-row div:nth-child(4) {
    border-top: 1px solid rgba(220, 82, 80, 0.18);
  }

  .review-form {
    grid-template-columns: 1fr;
  }

  .review-actions {
    flex-wrap: wrap;
  }
}
</style>
