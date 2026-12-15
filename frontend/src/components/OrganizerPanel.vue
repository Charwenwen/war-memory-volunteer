<script setup>
import { onMounted, reactive, ref } from 'vue'
import { api, formatDateTime } from '../lib/api'

const activities = ref([])
const selectedId = ref(null)
const applications = ref([])
const submissions = ref([])
const loading = ref(true)
const reviewLoading = ref(false)
const busy = ref(false)
const error = ref('')
const message = ref('')
const applicationNotes = reactive({})
const submissionNotes = reactive({})

function localInput(date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const defaultStart = new Date(Date.now() + 24 * 60 * 60 * 1000)
defaultStart.setHours(9, 0, 0, 0)
const defaultEnd = new Date(defaultStart.getTime() + 5 * 24 * 60 * 60 * 1000)
defaultEnd.setHours(18, 0, 0, 0)

const form = reactive({
  title: '',
  summary: '',
  description: '',
  location: '',
  theme: 'ARCHIVE',
  startAt: localInput(defaultStart),
  endAt: localInput(defaultEnd)
})

const themes = [
  { value: 'ARCHIVE', label: '史料整理' },
  { value: 'ORAL_HISTORY', label: '口述史采集' },
  { value: 'TOUR', label: '纪念空间服务' },
  { value: 'EDUCATION', label: '和平教育' },
  { value: 'MEMORY', label: '记忆寻访' }
]

const selectedActivity = () => activities.value.find((item) => item.id === selectedId.value) || null

function statusLabel(status) {
  return {
    PENDING_ADMIN: '待管理员审核',
    APPROVED: '已发布',
    REJECTED: '管理员已驳回',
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

function reviewStatusLabel(status) {
  return {
    PENDING_ORGANIZER: '待组织者审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }[status] || status
}

function reviewStatusClass(status) {
  return {
    PENDING_ORGANIZER: 'status-pending',
    APPROVED: 'status-approved',
    REJECTED: 'status-rejected'
  }[status] || 'status-pending'
}

function normalizeDateTime(value) {
  if (!value) return value
  return value.length === 16 ? `${value}:00` : value
}

async function loadActivities() {
  loading.value = true
  error.value = ''
  try {
    activities.value = await api('/api/organizer/activities')
    if (!selectedId.value || !activities.value.some((item) => item.id === selectedId.value)) {
      const approved = activities.value.find((item) => item.status === 'APPROVED')
      selectedId.value = approved?.id || activities.value[0]?.id || null
    }
    if (selectedId.value) await loadReviewData()
  } catch (err) {
    error.value = err.message || '活动列表读取失败'
  } finally {
    loading.value = false
  }
}

async function loadReviewData() {
  if (!selectedId.value) return
  reviewLoading.value = true
  try {
    const [apps, subs] = await Promise.all([
      api(`/api/organizer/activities/${selectedId.value}/applications`),
      api(`/api/organizer/activities/${selectedId.value}/submissions`)
    ])
    applications.value = apps
    submissions.value = subs
  } catch (err) {
    error.value = err.message || '审核数据读取失败'
  } finally {
    reviewLoading.value = false
  }
}

async function selectActivity(id) {
  selectedId.value = id
  message.value = ''
  await loadReviewData()
}

async function createActivity() {
  busy.value = true
  error.value = ''
  message.value = ''
  try {
    const created = await api('/api/organizer/activities', {
      method: 'POST',
      body: {
        ...form,
        startAt: normalizeDateTime(form.startAt),
        endAt: normalizeDateTime(form.endAt)
      }
    })
    message.value = `活动“${created.title}”已提交管理员审核。`
    Object.assign(form, {
      title: '',
      summary: '',
      description: '',
      location: '',
      theme: 'ARCHIVE',
      startAt: localInput(defaultStart),
      endAt: localInput(defaultEnd)
    })
    selectedId.value = created.id
    await loadActivities()
  } catch (err) {
    error.value = err.message || '活动申请提交失败'
  } finally {
    busy.value = false
  }
}

async function reviewApplication(id, decision) {
  busy.value = true
  error.value = ''
  message.value = ''
  try {
    await api(`/api/organizer/applications/${id}`, {
      method: 'PATCH',
      body: { decision, note: applicationNotes[id] || '' }
    })
    applicationNotes[id] = ''
    message.value = `报名申请已${decision === 'APPROVED' ? '通过' : '驳回'}。`
    await loadActivities()
  } catch (err) {
    error.value = err.message || '审核失败'
  } finally {
    busy.value = false
  }
}

async function reviewSubmission(id, decision) {
  busy.value = true
  error.value = ''
  message.value = ''
  try {
    await api(`/api/organizer/submissions/${id}`, {
      method: 'PATCH',
      body: { decision, note: submissionNotes[id] || '' }
    })
    submissionNotes[id] = ''
    message.value = `活动记录已${decision === 'APPROVED' ? '通过审核并公开展示' : '驳回'}。`
    await loadActivities()
  } catch (err) {
    error.value = err.message || '审核失败'
  } finally {
    busy.value = false
  }
}

onMounted(loadActivities)
</script>

<template>
  <div class="organizer-panel">
    <div class="panel-top">
      <span class="eyebrow">Organizer Console · 组织者协作中心</span>
      <h2>申请活动，审核内容</h2>
      <p>提交活动申请后等待管理员审核。活动发布后，在下方选择活动，审核志愿者报名以及活动期间上传的图片与评语。</p>
    </div>

    <div v-if="message" class="alert alert-success">{{ message }}</div>
    <div v-if="error" class="alert alert-error">{{ error }}</div>

    <section class="create-panel card-dark">
      <div class="section-title">
        <div>
          <span class="mini-code">New Proposal</span>
          <h3>申请组织志愿活动</h3>
        </div>
        <span class="rule-note">提交后状态为“待管理员审核”</span>
      </div>
      <form class="form-grid" @submit.prevent="createActivity">
        <div class="field full">
          <label for="org-title">活动名称</label>
          <input id="org-title" v-model="form.title" maxlength="160" required placeholder="例如：抗战史料数字整理志愿行动" />
        </div>
        <div class="field">
          <label for="org-theme">活动主题</label>
          <select id="org-theme" v-model="form.theme">
            <option v-for="item in themes" :key="item.value" :value="item.value">{{ item.label }}</option>
          </select>
        </div>
        <div class="field">
          <label for="org-location">活动地点</label>
          <input id="org-location" v-model="form.location" maxlength="180" required placeholder="线上 / 纪念馆 / 社区文化站" />
        </div>
        <div class="field">
          <label for="org-start">开始时间</label>
          <input id="org-start" v-model="form.startAt" type="datetime-local" required />
        </div>
        <div class="field">
          <label for="org-end">结束时间</label>
          <input id="org-end" v-model="form.endAt" type="datetime-local" required />
        </div>
        <div class="field full">
          <label for="org-summary">活动摘要</label>
          <input id="org-summary" v-model="form.summary" maxlength="480" required placeholder="用一两句话说明活动内容和参与方式" />
        </div>
        <div class="field full">
          <label for="org-description">详细说明</label>
          <textarea id="org-description" v-model="form.description" rows="5" required placeholder="说明活动任务、参与要求、材料边界、内容审核规则与注意事项"></textarea>
        </div>
        <div class="field full form-submit">
          <button class="btn btn-primary" type="submit" :disabled="busy">{{ busy ? '提交中...' : '提交管理员审核' }}</button>
        </div>
      </form>
    </section>

    <div v-if="loading" class="empty-state">正在读取活动...</div>
    <template v-else>
      <section class="my-activities">
        <div class="section-title">
          <div>
            <span class="mini-code">My Proposals</span>
            <h3>我申请的活动</h3>
          </div>
          <span class="rule-note">共 {{ activities.length }} 项</span>
        </div>
        <div v-if="!activities.length" class="empty-state">尚未提交活动申请。</div>
        <div v-else class="activity-list">
          <button
            v-for="item in activities"
            :key="item.id"
            class="organizer-activity"
            :class="{ active: selectedId === item.id }"
            type="button"
            @click="selectActivity(item.id)"
          >
            <div class="oa-head">
              <span class="status-pill" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</span>
              <span>#{{ item.id }}</span>
            </div>
            <h4>{{ item.title }}</h4>
            <p>{{ formatDateTime(item.startAt) }} 至 {{ formatDateTime(item.endAt) }}</p>
            <div class="oa-counts">
              <span>报名待审 {{ item.pendingApplicationCount }}</span>
              <span>内容待审 {{ item.pendingSubmissionCount }}</span>
            </div>
          </button>
        </div>
      </section>

      <section v-if="selectedActivity()" class="review-workspace">
        <div class="section-title workspace-title">
          <div>
            <span class="mini-code">Review Workspace</span>
            <h3>{{ selectedActivity().title }}</h3>
          </div>
          <span class="status-pill" :class="statusClass(selectedActivity().status)">{{ statusLabel(selectedActivity().status) }}</span>
        </div>
        <p v-if="selectedActivity().adminNote" class="admin-feedback">管理员意见：{{ selectedActivity().adminNote }}</p>
        <div v-if="selectedActivity().status !== 'APPROVED'" class="empty-state">
          活动尚未通过管理员审核或已被驳回。只有已发布活动可以审核报名和活动记录。
        </div>
        <div v-else-if="reviewLoading" class="empty-state">正在读取审核内容...</div>
        <div v-else class="review-columns">
          <div class="review-column card-dark">
            <div class="column-head">
              <h4>志愿者报名</h4>
              <span>{{ applications.length }} 条</span>
            </div>
            <div v-if="!applications.length" class="empty-state">暂无报名申请。</div>
            <article v-for="item in applications" :key="item.id" class="review-row">
              <div class="row-head">
                <div>
                  <strong>{{ item.volunteerName }}</strong>
                  <span>@{{ item.volunteerUsername }} · {{ formatDateTime(item.createdAt) }}</span>
                </div>
                <span class="status-pill" :class="reviewStatusClass(item.status)">{{ reviewStatusLabel(item.status) }}</span>
              </div>
              <p class="row-note">{{ item.note || '未填写报名说明' }}</p>
              <p v-if="item.organizerNote" class="organizer-note">审核回复：{{ item.organizerNote }}</p>
              <div v-if="item.status === 'PENDING_ORGANIZER'" class="row-review">
                <input v-model="applicationNotes[item.id]" placeholder="填写审核回复（可选）" />
                <button class="btn btn-primary btn-small" type="button" :disabled="busy" @click="reviewApplication(item.id, 'APPROVED')">通过</button>
                <button class="btn btn-danger btn-small" type="button" :disabled="busy" @click="reviewApplication(item.id, 'REJECTED')">驳回</button>
              </div>
            </article>
          </div>

          <div class="review-column card-dark">
            <div class="column-head">
              <h4>图片与评语</h4>
              <span>{{ submissions.length }} 条</span>
            </div>
            <div v-if="!submissions.length" class="empty-state">暂无活动记录。</div>
            <article v-for="item in submissions" :key="item.id" class="review-row">
              <div class="submission-thumb" v-if="item.imageUrl">
                <img :src="item.imageUrl" :alt="`${item.volunteerName} 上传的活动图片`" loading="lazy" />
              </div>
              <div class="row-head">
                <div>
                  <strong>{{ item.volunteerName }}</strong>
                  <span>{{ formatDateTime(item.createdAt) }}</span>
                </div>
                <span class="status-pill" :class="reviewStatusClass(item.status)">{{ reviewStatusLabel(item.status) }}</span>
              </div>
              <p class="row-note">{{ item.comment || '仅上传图片，未填写评语' }}</p>
              <p v-if="item.organizerNote" class="organizer-note">审核回复：{{ item.organizerNote }}</p>
              <div v-if="item.status === 'PENDING_ORGANIZER'" class="row-review">
                <input v-model="submissionNotes[item.id]" placeholder="填写审核回复（可选）" />
                <button class="btn btn-primary btn-small" type="button" :disabled="busy" @click="reviewSubmission(item.id, 'APPROVED')">通过并公开</button>
                <button class="btn btn-danger btn-small" type="button" :disabled="busy" @click="reviewSubmission(item.id, 'REJECTED')">驳回</button>
              </div>
            </article>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.organizer-panel {
  display: flex;
  flex-direction: column;
  gap: 22px;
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

.create-panel {
  padding: 26px;
}

.section-title {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 19px;
}

.mini-code {
  color: #e87872;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.section-title h3 {
  margin-top: 7px;
  font-family: var(--display);
  font-size: 25px;
}

.rule-note {
  color: rgba(246, 237, 231, 0.47);
  font-size: 10.5px;
}

.form-submit {
  align-items: flex-start;
}

.my-activities {
  margin-top: 5px;
}

.activity-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 13px;
}

.organizer-activity {
  display: flex;
  flex-direction: column;
  padding: 18px;
  border: 1px solid rgba(246, 237, 231, 0.12);
  border-radius: 10px;
  background: rgba(33, 8, 11, 0.72);
  color: var(--lt);
  text-align: left;
  transition: border-color 0.25s, background 0.25s, transform 0.25s;
}

.organizer-activity:hover,
.organizer-activity.active {
  border-color: rgba(235, 96, 92, 0.54);
  background: rgba(102, 13, 19, 0.68);
  transform: translateY(-2px);
}

.oa-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  color: rgba(246, 237, 231, 0.4);
  font-family: var(--util);
  font-size: 9px;
}

.organizer-activity h4 {
  min-height: 2.5em;
  font-family: var(--display);
  font-size: 19px;
  line-height: 1.3;
}

.organizer-activity > p {
  margin-top: 10px;
  color: rgba(246, 237, 231, 0.5);
  font-size: 10.5px;
  line-height: 1.55;
}

.oa-counts {
  display: flex;
  flex-wrap: wrap;
  gap: 7px 13px;
  margin-top: 16px;
  padding-top: 13px;
  border-top: 1px solid rgba(246, 237, 231, 0.09);
  color: rgba(246, 237, 231, 0.67);
  font-size: 10px;
}

.workspace-title {
  align-items: center;
  margin-top: 20px;
}

.admin-feedback {
  margin-bottom: 16px;
  padding: 11px 13px;
  border-left: 3px solid var(--red-hi);
  background: rgba(142, 16, 23, 0.22);
  color: rgba(246, 237, 231, 0.75);
  font-size: 12px;
}

.review-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  align-items: start;
}

.review-column {
  padding: 20px;
}

.column-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
  padding-bottom: 13px;
  border-bottom: 1px solid rgba(246, 237, 231, 0.11);
}

.column-head h4 {
  font-family: var(--display);
  font-size: 22px;
}

.column-head span {
  color: #e87872;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
}

.review-row {
  padding: 16px 0;
  border-bottom: 1px solid rgba(246, 237, 231, 0.09);
}

.review-row:last-child {
  border-bottom: 0;
}

.row-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 15px;
}

.row-head strong {
  display: block;
  font-family: var(--display);
  font-size: 16px;
}

.row-head div span {
  display: block;
  margin-top: 3px;
  color: rgba(246, 237, 231, 0.43);
  font-size: 9.5px;
}

.row-note {
  margin: 11px 0;
  color: rgba(246, 237, 231, 0.7);
  font-size: 12px;
  line-height: 1.7;
}

.organizer-note {
  color: #b9dcc9;
  font-size: 11px;
  line-height: 1.6;
}

.row-review {
  display: grid;
  grid-template-columns: 1fr auto auto;
  gap: 7px;
  align-items: center;
  margin-top: 13px;
}

.row-review input {
  min-width: 0;
  padding: 9px 10px;
  border: 1px solid rgba(246, 237, 231, 0.14);
  border-radius: 7px;
  background: rgba(255, 255, 255, 0.05);
  color: var(--lt);
  font-size: 11px;
}

.submission-thumb {
  margin-bottom: 12px;
  overflow: hidden;
  border-radius: 8px;
}

.submission-thumb img {
  width: 100%;
  max-height: 210px;
  object-fit: cover;
  filter: saturate(0.78);
}

@media (max-width: 1000px) {
  .activity-list {
    grid-template-columns: repeat(2, 1fr);
  }

  .review-columns {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 650px) {
  .activity-list {
    grid-template-columns: 1fr;
  }

  .row-review {
    grid-template-columns: 1fr 1fr;
  }

  .row-review input {
    grid-column: 1 / -1;
  }

  .section-title {
    display: block;
  }

  .rule-note {
    display: block;
    margin-top: 8px;
  }
}
</style>
