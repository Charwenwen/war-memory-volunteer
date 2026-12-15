<script setup>
import { computed, onMounted, ref } from 'vue'
import { api, formatDateTime } from '../lib/api'

const applications = ref([])
const submissions = ref([])
const loading = ref(true)
const error = ref('')

const approvedCount = computed(() => applications.value.filter((item) => item.status === 'APPROVED').length)
const pendingCount = computed(() => applications.value.filter((item) => item.status === 'PENDING_ORGANIZER').length)
const publicRecordCount = computed(() => submissions.value.filter((item) => item.status === 'APPROVED').length)

function statusLabel(status) {
  return {
    PENDING_ORGANIZER: '待组织者审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }[status] || status
}

function statusClass(status) {
  return {
    PENDING_ORGANIZER: 'status-pending',
    APPROVED: 'status-approved',
    REJECTED: 'status-rejected'
  }[status] || 'status-pending'
}

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const [apps, subs] = await Promise.all([
      api('/api/volunteer/applications'),
      api('/api/volunteer/submissions')
    ])
    applications.value = apps
    submissions.value = subs
  } catch (err) {
    error.value = err.message || '数据读取失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="volunteer-panel">
    <div class="panel-top">
      <div>
        <span class="eyebrow">Volunteer Center · 志愿者协作中心</span>
        <h2>我的报名与活动记录</h2>
        <p>报名申请由组织者审核。报名通过后，仅在活动进行期间可以进入活动页面提交图片与评语；提交内容还需组织者审核后才会公开展示。</p>
      </div>
      <RouterLink class="btn btn-primary" to="/activities">浏览并报名志愿活动</RouterLink>
    </div>

    <div class="stat-row">
      <div><span>已通过报名</span><strong>{{ approvedCount }}</strong></div>
      <div><span>待审核报名</span><strong>{{ pendingCount }}</strong></div>
      <div><span>已提交记录</span><strong>{{ submissions.length }}</strong></div>
      <div><span>已公开记录</span><strong>{{ publicRecordCount }}</strong></div>
    </div>

    <div v-if="error" class="alert alert-error">{{ error }}</div>
    <div v-if="loading" class="empty-state">正在读取我的活动...</div>

    <template v-else>
      <section class="panel-block">
        <div class="block-head">
          <div>
            <span class="mini-code">My Applications</span>
            <h3>报名申请</h3>
          </div>
          <span>{{ applications.length }} 条</span>
        </div>
        <div v-if="!applications.length" class="empty-state">
          你还没有报名任何活动。
          <RouterLink class="empty-link" to="/activities">查看可报名活动 →</RouterLink>
        </div>
        <div v-else class="application-list">
          <article v-for="item in applications" :key="item.id" class="application-card card-dark">
            <div class="card-top">
              <div>
                <span class="code">Application #{{ item.id }}</span>
                <h4>{{ item.activityTitle }}</h4>
              </div>
              <span class="status-pill" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</span>
            </div>
            <p class="my-note">{{ item.note || '未填写报名说明' }}</p>
            <p v-if="item.organizerNote" class="reply-note">组织者回复：{{ item.organizerNote }}</p>
            <div class="card-foot">
              <span>提交于 {{ formatDateTime(item.createdAt) }}</span>
              <RouterLink :to="`/activities/${item.activityId}`">
                {{ item.status === 'APPROVED' ? '进入活动页面上传记录' : '查看活动详情' }} <span aria-hidden="true">↗</span>
              </RouterLink>
            </div>
          </article>
        </div>
      </section>

      <section class="panel-block">
        <div class="block-head">
          <div>
            <span class="mini-code">My Submissions</span>
            <h3>我上传的图片与评语</h3>
          </div>
          <span>{{ submissions.length }} 条</span>
        </div>
        <div v-if="!submissions.length" class="empty-state">尚未提交活动图片或评语。活动开始后，可在已通过报名的活动页面提交。</div>
        <div v-else class="submission-list">
          <article v-for="item in submissions" :key="item.id" class="submission-row card-dark">
            <div v-if="item.imageUrl" class="sub-image">
              <img :src="item.imageUrl" :alt="`${item.activityTitle} 活动记录图片`" loading="lazy" />
            </div>
            <div class="sub-body">
              <div class="card-top">
                <div>
                  <span class="code">{{ item.activityTitle }}</span>
                  <h4>{{ item.comment || '仅上传图片，未填写评语' }}</h4>
                </div>
                <span class="status-pill" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</span>
              </div>
              <p v-if="item.organizerNote" class="reply-note">组织者回复：{{ item.organizerNote }}</p>
              <div class="card-foot">
                <span>提交于 {{ formatDateTime(item.createdAt) }}</span>
                <RouterLink :to="`/activities/${item.activityId}`">查看活动页面 ↗</RouterLink>
              </div>
            </div>
          </article>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.volunteer-panel {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.panel-top {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
}

.panel-top h2 {
  margin: 10px 0 8px;
  font-family: var(--display);
  font-size: clamp(31px, 3.8vw, 46px);
}

.panel-top p {
  max-width: 760px;
  color: rgba(246, 237, 231, 0.62);
  font-size: 13px;
  line-height: 1.75;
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

.panel-block {
  padding-top: 7px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
  padding-bottom: 13px;
  border-bottom: 1px solid rgba(246, 237, 231, 0.12);
}

.mini-code,
.code {
  color: #e87872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.block-head h3 {
  margin-top: 6px;
  font-family: var(--display);
  font-size: 26px;
}

.block-head > span {
  color: rgba(246, 237, 231, 0.46);
  font-family: var(--util);
  font-size: 10px;
}

.application-list,
.submission-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.application-card {
  padding: 21px;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 15px;
}

.card-top h4 {
  margin-top: 7px;
  font-family: var(--display);
  font-size: 20px;
  line-height: 1.36;
}

.my-note {
  margin: 15px 0 11px;
  color: rgba(246, 237, 231, 0.68);
  font-size: 12.5px;
  line-height: 1.7;
}

.reply-note {
  margin-top: 10px;
  padding: 10px 11px;
  border-left: 2px solid #e16b66;
  background: rgba(142, 16, 23, 0.2);
  color: rgba(246, 237, 231, 0.72);
  font-size: 11.5px;
  line-height: 1.6;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 17px;
  padding-top: 13px;
  border-top: 1px solid rgba(246, 237, 231, 0.09);
  color: rgba(246, 237, 231, 0.42);
  font-size: 10px;
}

.card-foot a {
  flex: none;
  color: #f18b86;
  font-weight: 650;
}

.empty-link {
  display: inline-block;
  margin-left: 8px;
  color: var(--red-hi);
}

.submission-row {
  display: grid;
  grid-template-columns: 150px 1fr;
  overflow: hidden;
}

.submission-row.no-image {
  grid-template-columns: 1fr;
}

.sub-image img {
  width: 100%;
  height: 100%;
  min-height: 190px;
  object-fit: cover;
  filter: saturate(0.78);
}

.sub-body {
  padding: 20px;
}

@media (max-width: 850px) {
  .panel-top {
    display: block;
  }

  .panel-top > a {
    margin-top: 18px;
  }

  .application-list,
  .submission-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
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

  .submission-row {
    grid-template-columns: 1fr;
  }

  .sub-image img {
    height: 200px;
  }

  .card-foot {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
