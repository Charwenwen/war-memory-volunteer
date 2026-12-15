<script setup>
import { onMounted, ref } from 'vue'
import PageHero from '../components/PageHero.vue'
import ActivityCard from '../components/ActivityCard.vue'
import { api } from '../lib/api'
import memorialImage from '../assets/images/memorial-hall.jpg'

const activities = ref([])
const loading = ref(true)
const error = ref('')
const keyword = ref('')
const theme = ref('')

const themes = [
  { value: '', label: '全部主题' },
  { value: 'ARCHIVE', label: '史料整理' },
  { value: 'ORAL_HISTORY', label: '口述史' },
  { value: 'TOUR', label: '纪念空间服务' },
  { value: 'EDUCATION', label: '和平教育' },
  { value: 'MEMORY', label: '记忆寻访' }
]

async function loadActivities() {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams()
    if (keyword.value.trim()) params.set('keyword', keyword.value.trim())
    if (theme.value) params.set('theme', theme.value)
    const query = params.toString()
    const data = await api(`/api/activities${query ? `?${query}` : ''}`)
    activities.value = Array.isArray(data) ? data : []
  } catch (err) {
    error.value = err.message || '活动加载失败'
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  keyword.value = ''
  theme.value = ''
  loadActivities()
}

onMounted(loadActivities)
</script>

<template>
  <div class="activities-page">
    <PageHero
      eyebrow="Volunteer Activities · Peace In Action"
      title="志愿者活动"
      accent="与和平行动"
      :image="memorialImage"
      description="参加史料整理、口述史采集、纪念空间服务与和平教育志愿活动。志愿者注册后申请参加，组织者申请发起活动，管理员负责审核活动发布。"
    >
      <template #actions>
        <RouterLink class="btn btn-primary" to="/register">注册志愿者 / 组织者</RouterLink>
        <RouterLink class="btn btn-outline" to="/dashboard">进入协作中心</RouterLink>
      </template>
    </PageHero>

    <section class="section section-paper">
      <div class="container">
        <div class="filter-panel panel" v-reveal>
          <form class="filter-form" @submit.prevent="loadActivities">
            <div class="field">
              <label for="activity-search">搜索活动</label>
              <input id="activity-search" v-model="keyword" type="search" placeholder="标题、地点或活动内容" />
            </div>
            <div class="field">
              <label for="activity-theme">活动主题</label>
              <select id="activity-theme" v-model="theme">
                <option v-for="item in themes" :key="item.value" :value="item.value">{{ item.label }}</option>
              </select>
            </div>
            <div class="filter-actions">
              <button class="btn btn-dark" type="submit">筛选活动</button>
              <button class="btn btn-outline" type="button" @click="resetFilters">重置</button>
            </div>
          </form>
        </div>

        <div class="result-head">
          <h2>已通过管理员审核的活动</h2>
          <span>共 {{ activities.length }} 项</span>
        </div>

        <div v-if="loading" class="empty-state">正在读取志愿活动...</div>
        <div v-else-if="error" class="alert alert-error">{{ error }}</div>
        <div v-else-if="!activities.length" class="empty-state">没有符合条件的活动。可以调整关键词或活动主题。</div>
        <div v-else class="activity-grid">
          <ActivityCard
            v-for="(activity, index) in activities"
            :key="activity.id"
            v-reveal="index * 60"
            :activity="activity"
          />
        </div>
      </div>
    </section>

    <section class="section section-dark workflow-section">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">How It Works · 协作流程</span>
            <h2 class="display-title">每一次上传与评语，<br /><span class="accent">都要经过组织者审核。</span></h2>
          </div>
          <p class="lead" v-reveal="100">平台将活动发布、报名审核与内容审核分开：管理员审核活动申请，组织者审核志愿者报名和活动期间上传的图片、评语；只有通过审核的内容才会展示在活动页面。</p>
        </div>
        <div class="workflow-grid">
          <article v-reveal><span>01</span><h3>组织者申请活动</h3><p>注册组织者账号，填写活动时间、地点、介绍并发起活动申请。</p></article>
          <article v-reveal="70"><span>02</span><h3>管理员审核发布</h3><p>管理员账号 admin / 123 审核组织者提交的活动，通过后才进入公开列表。</p></article>
          <article v-reveal="140"><span>03</span><h3>志愿者报名参加</h3><p>注册志愿者账号并报名，组织者审核通过后，志愿者可在活动期间上传图片和评语。</p></article>
          <article v-reveal="210"><span>04</span><h3>组织者审核内容</h3><p>组织者审核志愿者提交的图片与评语，通过后在对应活动页面公开展示。</p></article>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.filter-panel {
  margin-bottom: 34px;
}

.filter-form {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(180px, 0.7fr) auto;
  gap: 16px;
  align-items: end;
}

.filter-actions {
  display: flex;
  gap: 9px;
}

.result-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(27, 16, 17, 0.16);
}

.result-head h2 {
  font-family: var(--display);
  font-size: clamp(25px, 3vw, 34px);
}

.result-head span {
  color: var(--red);
  font-family: var(--util);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.1em;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.workflow-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.workflow-grid article {
  min-height: 230px;
  padding: 24px;
  border: 1px solid rgba(246, 237, 231, 0.13);
  border-radius: 10px;
  background: rgba(33, 8, 11, 0.68);
}

.workflow-grid span {
  color: #e97872;
  font-family: var(--util);
  font-size: 12px;
  font-weight: 700;
}

.workflow-grid h3 {
  margin: 29px 0 12px;
  font-family: var(--display);
  font-size: 22px;
}

.workflow-grid p {
  color: rgba(246, 237, 231, 0.64);
  font-size: 12.5px;
  line-height: 1.74;
}

@media (max-width: 960px) {
  .activity-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .workflow-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .filter-form {
    grid-template-columns: 1fr;
  }

  .filter-actions {
    flex-wrap: wrap;
  }
}

@media (max-width: 580px) {
  .activity-grid,
  .workflow-grid {
    grid-template-columns: 1fr;
  }
}
</style>
