<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api, formatDate, formatDateTime } from '../lib/api'
import { useAuth } from '../stores/auth'
import memorialHall from '../assets/images/memorial-hall.jpg'
import memorialSquare from '../assets/images/memorial-square.jpg'
import survivors from '../assets/images/survivors.jpg'
import committee1937 from '../assets/images/committee-1937.jpg'
import rabeHouse from '../assets/images/rabe-house.jpg'

const route = useRoute()
const auth = useAuth()
const detail = ref(null)
const loading = ref(true)
const error = ref('')
const myApplication = ref(null)
const applicationNote = ref('')
const applicationBusy = ref(false)
const applicationMessage = ref({ type: '', text: '' })
const recordComment = ref('')
const recordFile = ref(null)
const submissionBusy = ref(false)
const submissionMessage = ref({ type: '', text: '' })

const themeMap = {
  MEMORY: { label: '记忆寻访', image: memorialSquare },
  ARCHIVE: { label: '史料整理', image: survivors },
  ORAL_HISTORY: { label: '口述史', image: committee1937 },
  TOUR: { label: '纪念空间', image: memorialHall },
  EDUCATION: { label: '和平教育', image: rabeHouse }
}

const activity = computed(() => detail.value?.activity || null)
const submissions = computed(() => detail.value?.submissions || [])
const themeMeta = computed(() => themeMap[activity.value?.theme] || themeMap.MEMORY)
const isVolunteer = computed(() => auth.state.user?.role === 'VOLUNTEER')
const isOrganizer = computed(() => auth.state.user?.role === 'ORGANIZER')
const isAdmin = computed(() => auth.state.user?.role === 'ADMIN')
const applicationApproved = computed(() => myApplication.value?.status === 'APPROVED')
const canUpload = computed(() => isVolunteer.value && applicationApproved.value && activity.value?.activeNow)
const applicationStatus = computed(() => {
  const status = myApplication.value?.status
  if (status === 'APPROVED') return { label: '报名已通过', className: 'status-approved' }
  if (status === 'REJECTED') return { label: '报名未通过', className: 'status-rejected' }
  if (status === 'PENDING_ORGANIZER') return { label: '等待组织者审核', className: 'status-pending' }
  return null
})

const heroStyle = computed(() => ({
  '--page-image': `url(${themeMeta.value.image})`
}))

async function loadDetail() {
  loading.value = true
  error.value = ''
  try {
    detail.value = await api(`/api/activities/${route.params.id}`)
    await loadMyApplication()
  } catch (err) {
    error.value = err.message || '活动加载失败'
  } finally {
    loading.value = false
  }
}

async function loadMyApplication() {
  myApplication.value = null
  if (!auth.isAuthenticated.value || !isVolunteer.value) return
  try {
    const list = await api('/api/volunteer/applications')
    myApplication.value = list.find((item) => Number(item.activityId) === Number(route.params.id)) || null
  } catch {
    myApplication.value = null
  }
}

async function applyActivity() {
  applicationMessage.value = { type: '', text: '' }
  if (!auth.isAuthenticated.value) {
    applicationMessage.value = { type: 'error', text: '请先登录志愿者账号再报名。' }
    return
  }
  applicationBusy.value = true
  try {
    myApplication.value = await api(`/api/volunteer/activities/${route.params.id}/apply`, {
      method: 'POST',
      body: { note: applicationNote.value }
    })
    applicationMessage.value = { type: 'success', text: '报名申请已提交，等待组织者审核。' }
  } catch (err) {
    applicationMessage.value = { type: 'error', text: err.message || '报名失败' }
  } finally {
    applicationBusy.value = false
  }
}

function onFileChange(event) {
  const file = event.target.files?.[0] || null
  if (file && file.size > 8 * 1024 * 1024) {
    recordFile.value = null
    event.target.value = ''
    submissionMessage.value = { type: 'error', text: '单张图片不能超过 8MB。' }
    return
  }
  recordFile.value = file
}

async function submitRecord() {
  submissionMessage.value = { type: '', text: '' }
  if (!recordFile.value && !recordComment.value.trim()) {
    submissionMessage.value = { type: 'error', text: '请至少上传一张图片或填写评语。' }
    return
  }
  submissionBusy.value = true
  try {
    const form = new FormData()
    form.append('comment', recordComment.value)
    if (recordFile.value) form.append('image', recordFile.value)
    await api(`/api/volunteer/activities/${route.params.id}/submissions`, {
      method: 'POST',
      body: form
    })
    recordComment.value = ''
    recordFile.value = null
    submissionMessage.value = { type: 'success', text: '活动记录已提交，组织者审核通过后会展示在本页。' }
  } catch (err) {
    submissionMessage.value = { type: 'error', text: err.message || '提交失败' }
  } finally {
    submissionBusy.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <div class="activity-detail-page">
    <div v-if="loading" class="detail-loading">正在读取活动详情...</div>
    <div v-else-if="error" class="detail-error container">
      <div class="alert alert-error">{{ error }}</div>
      <RouterLink class="btn btn-primary" to="/activities">返回活动列表</RouterLink>
    </div>

    <template v-else-if="activity">
      <section class="activity-hero" :style="heroStyle">
        <div class="activity-hero-shade"></div>
        <div class="container activity-hero-inner">
          <div>
            <div class="hero-badges">
              <span class="hero-theme">{{ themeMeta.label }}</span>
              <span v-if="activity.activeNow" class="status-pill status-active">活动进行中</span>
            </div>
            <h1>{{ activity.title }}</h1>
            <p>{{ activity.summary }}</p>
          </div>
          <RouterLink class="btn btn-outline" to="/activities">← 返回全部活动</RouterLink>
        </div>
      </section>

      <section class="section section-paper detail-body">
        <div class="container detail-layout">
          <div class="detail-main">
            <article class="detail-section panel" v-reveal>
              <span class="eyebrow">Activity Brief · 活动说明</span>
              <h2>活动内容与参与要求</h2>
              <div class="prose-block activity-description">
                <p v-for="(paragraph, index) in activity.description.split('\n').filter(Boolean)" :key="index">{{ paragraph }}</p>
              </div>
            </article>

            <article class="detail-section panel approved-records" v-reveal="80">
              <div class="records-head">
                <div>
                  <span class="eyebrow">Approved Records · 已审核展示</span>
                  <h2>志愿者活动记录</h2>
                </div>
                <span>{{ submissions.length }} 条公开记录</span>
              </div>
              <div v-if="!submissions.length" class="empty-state">
                暂无通过组织者审核的图片或评语。活动期间提交的内容需审核后才会显示在这里。
              </div>
              <div v-else class="submission-grid">
                <article v-for="(item, index) in submissions" :key="item.id" class="submission-card" v-reveal="index * 50">
                  <img v-if="item.imageUrl" :src="item.imageUrl" :alt="`${item.volunteerName} 上传的活动记录图片`" loading="lazy" />
                  <div v-if="item.comment" class="submission-comment">“{{ item.comment }}”</div>
                  <div class="submission-meta">
                    <strong>{{ item.volunteerName }}</strong>
                    <span>{{ formatDate(item.createdAt, true) }}</span>
                  </div>
                </article>
              </div>
            </article>
          </div>

          <aside class="detail-sidebar">
            <div class="action-card card-dark">
              <div class="action-head">
                <span class="action-label">Activity Info</span>
                <span v-if="applicationStatus" class="status-pill" :class="applicationStatus.className">{{ applicationStatus.label }}</span>
              </div>
              <dl class="activity-info">
                <div><dt>活动时间</dt><dd>{{ formatDateTime(activity.startAt) }}<br />至 {{ formatDateTime(activity.endAt) }}</dd></div>
                <div><dt>活动地点</dt><dd>{{ activity.location }}</dd></div>
                <div><dt>发起组织</dt><dd>{{ activity.organizerName }}</dd></div>
                <div><dt>参与情况</dt><dd>{{ activity.participantCount }} 位志愿者已通过报名</dd></div>
              </dl>

              <div v-if="!auth.isAuthenticated.value" class="action-zone">
                <p>登录志愿者账号后可以申请参加该活动。</p>
                <RouterLink class="btn btn-primary" :to="{ path: '/login', query: { redirect: route.fullPath } }">登录后报名</RouterLink>
                <RouterLink class="action-text-link" to="/register">还没有账号？注册志愿者</RouterLink>
              </div>

              <div v-else-if="isVolunteer" class="action-zone">
                <template v-if="!myApplication">
                  <label class="field-label" for="apply-note">报名说明</label>
                  <textarea id="apply-note" v-model="applicationNote" rows="3" maxlength="480" placeholder="简要说明相关经验与参与意愿"></textarea>
                  <button class="btn btn-primary full-button" type="button" :disabled="applicationBusy" @click="applyActivity">
                    {{ applicationBusy ? '提交中...' : '申请参加活动' }}
                  </button>
                </template>
                <template v-else>
                  <div class="application-note">
                    <strong>我的报名</strong>
                    <p>{{ myApplication.note || '未填写报名说明' }}</p>
                    <small v-if="myApplication.organizerNote">组织者回复：{{ myApplication.organizerNote }}</small>
                  </div>
                </template>

                <div v-if="applicationMessage.text" class="alert" :class="applicationMessage.type === 'error' ? 'alert-error' : 'alert-success'">
                  {{ applicationMessage.text }}
                </div>

                <div v-if="isVolunteer && applicationApproved" class="upload-zone">
                  <div class="upload-title">
                    <strong>上传活动记录</strong>
                    <span>{{ activity.activeNow ? '活动进行中，可提交图片与评语' : '仅在活动进行期间开放上传' }}</span>
                  </div>
                  <template v-if="canUpload">
                    <label class="field-label" for="record-image">活动图片（JPG / PNG / WebP，≤ 8MB）</label>
                    <input id="record-image" type="file" accept="image/jpeg,image/png,image/webp" @change="onFileChange" />
                    <label class="field-label" for="record-comment">活动评语</label>
                    <textarea id="record-comment" v-model="recordComment" rows="4" maxlength="1000" placeholder="写下参与过程、史料收获或活动感想"></textarea>
                    <button class="btn btn-light full-button" type="button" :disabled="submissionBusy" @click="submitRecord">
                      {{ submissionBusy ? '提交中...' : '提交给组织者审核' }}
                    </button>
                    <p class="upload-hint">提交后的图片与评语进入“待组织者审核”，审核通过后才会显示在活动页面。</p>
                  </template>
                  <p v-else class="upload-closed">当前不在活动时间内，无法上传活动记录。</p>
                  <div v-if="submissionMessage.text" class="alert" :class="submissionMessage.type === 'error' ? 'alert-error' : 'alert-success'">
                    {{ submissionMessage.text }}
                  </div>
                </div>
              </div>

              <div v-else-if="isOrganizer" class="action-zone">
                <p>组织者账号可以进入协作中心审核报名申请、活动图片与评语。</p>
                <RouterLink class="btn btn-light full-button" to="/dashboard">进入组织者协作中心</RouterLink>
              </div>

              <div v-else-if="isAdmin" class="action-zone">
                <p>管理员账号负责审核组织者提交的活动申请。</p>
                <RouterLink class="btn btn-light full-button" to="/dashboard">进入管理员审核台</RouterLink>
              </div>
            </div>
          </aside>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.detail-loading,
.detail-error {
  min-height: 70vh;
  padding: 150px 0 80px;
}

.detail-loading {
  display: grid;
  place-items: center;
  color: var(--lt-muted);
}

.detail-error {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: flex-start;
}

.activity-hero {
  position: relative;
  min-height: 460px;
  padding: 150px 0 72px;
  overflow: hidden;
  background:
    linear-gradient(90deg, rgba(18, 3, 5, 0.97) 0%, rgba(52, 6, 10, 0.92) 42%, rgba(43, 5, 9, 0.42) 100%),
    var(--page-image) center / cover no-repeat,
    #260609;
  color: var(--lt);
}

.activity-hero-shade {
  position: absolute;
  inset: 16px;
  border: 1px solid rgba(246, 237, 231, 0.15);
  pointer-events: none;
}

.activity-hero-inner {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 36px;
}

.hero-badges {
  display: flex;
  align-items: center;
  gap: 9px;
}

.hero-theme {
  padding: 5px 9px;
  border: 1px solid rgba(246, 237, 231, 0.28);
  border-radius: 999px;
  color: rgba(246, 237, 231, 0.78);
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.activity-hero h1 {
  max-width: 850px;
  margin: 18px 0 16px;
  font-family: var(--display);
  font-size: clamp(42px, 6vw, 78px);
  line-height: 1.05;
  letter-spacing: -0.045em;
}

.activity-hero p {
  max-width: 740px;
  color: rgba(246, 237, 231, 0.76);
  font-size: 14.5px;
  line-height: 1.8;
}

.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(300px, 0.65fr);
  gap: 28px;
  align-items: start;
}

.detail-main {
  display: flex;
  flex-direction: column;
  gap: 22px;
  min-width: 0;
}

.detail-section {
  padding: clamp(24px, 3vw, 38px);
}

.detail-section h2 {
  margin: 13px 0 20px;
  font-family: var(--display);
  font-size: clamp(28px, 3.2vw, 42px);
  line-height: 1.16;
}

.activity-description {
  max-width: 820px;
}

.records-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 24px;
}

.records-head h2 {
  margin-bottom: 0;
}

.records-head > span {
  flex: none;
  color: var(--red);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.submission-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.submission-card {
  overflow: hidden;
  border: 1px solid rgba(27, 16, 17, 0.14);
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.36);
}

.submission-card img {
  width: 100%;
  height: 210px;
  object-fit: cover;
  filter: saturate(0.78) contrast(1.04);
}

.submission-comment {
  padding: 18px 18px 8px;
  color: var(--ink);
  font-family: var(--display);
  font-size: 16px;
  font-weight: 650;
  line-height: 1.65;
}

.submission-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 18px 17px;
  color: rgba(27, 16, 17, 0.54);
  font-size: 10.5px;
}

.submission-meta strong {
  color: var(--red);
}

.detail-sidebar {
  position: sticky;
  top: 94px;
}

.action-card {
  padding: 25px;
}

.action-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.action-label {
  color: #e87872;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.15em;
  text-transform: uppercase;
}

.activity-info {
  margin: 18px 0 22px;
  border-top: 1px solid rgba(246, 237, 231, 0.11);
}

.activity-info > div {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 13px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(246, 237, 231, 0.1);
}

.activity-info dt {
  color: rgba(246, 237, 231, 0.45);
  font-size: 10px;
  font-weight: 650;
}

.activity-info dd {
  color: rgba(246, 237, 231, 0.82);
  font-size: 12px;
  line-height: 1.55;
}

.action-zone {
  display: flex;
  flex-direction: column;
  gap: 11px;
}

.action-zone > p {
  color: rgba(246, 237, 231, 0.66);
  font-size: 12.5px;
  line-height: 1.7;
}

.field-label {
  display: block;
  color: rgba(246, 237, 231, 0.6);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.action-zone textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid rgba(246, 237, 231, 0.15);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.06);
  color: var(--lt);
  font-size: 12.5px;
  line-height: 1.6;
  resize: vertical;
}

.action-zone input[type="file"] {
  width: 100%;
  padding: 10px;
  border: 1px dashed rgba(246, 237, 231, 0.24);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  color: rgba(246, 237, 231, 0.72);
  font-size: 11px;
}

.full-button {
  width: 100%;
}

.action-text-link {
  color: #f09a95;
  font-size: 11.5px;
}

.application-note {
  padding: 14px;
  border: 1px solid rgba(246, 237, 231, 0.12);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
}

.application-note strong {
  display: block;
  margin-bottom: 7px;
  color: #f09a95;
  font-size: 11px;
}

.application-note p,
.application-note small {
  display: block;
  color: rgba(246, 237, 231, 0.65);
  font-size: 11.5px;
  line-height: 1.65;
}

.application-note small {
  margin-top: 9px;
  padding-top: 9px;
  border-top: 1px solid rgba(246, 237, 231, 0.1);
}

.upload-zone {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid rgba(246, 237, 231, 0.14);
}

.upload-title strong {
  display: block;
  font-family: var(--display);
  font-size: 19px;
}

.upload-title span {
  display: block;
  margin-top: 4px;
  color: rgba(246, 237, 231, 0.52);
  font-size: 10.5px;
  line-height: 1.5;
}

.upload-hint,
.upload-closed {
  color: rgba(246, 237, 231, 0.5);
  font-size: 10.5px;
  line-height: 1.6;
}

@media (max-width: 960px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-sidebar {
    position: static;
  }
}

@media (max-width: 720px) {
  .activity-hero {
    padding: 120px 0 50px;
  }

  .activity-hero-shade {
    inset: 10px;
  }

  .activity-hero-inner {
    display: block;
  }

  .activity-hero-inner > a {
    margin-top: 22px;
  }

  .submission-grid {
    grid-template-columns: 1fr;
  }

  .records-head {
    display: block;
  }

  .records-head > span {
    display: block;
    margin-top: 10px;
  }
}
</style>
