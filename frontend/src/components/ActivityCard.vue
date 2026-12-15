<script setup>
import { computed } from 'vue'
import { formatDate } from '../lib/api'
import memorialHall from '../assets/images/memorial-hall.jpg'
import memorialSquare from '../assets/images/memorial-square.jpg'
import survivors from '../assets/images/survivors.jpg'
import committee1937 from '../assets/images/committee-1937.jpg'
import rabeHouse from '../assets/images/rabe-house.jpg'

const props = defineProps({
  activity: { type: Object, required: true }
})

const themeMap = {
  MEMORY: { label: '记忆寻访', image: memorialSquare },
  ARCHIVE: { label: '史料整理', image: survivors },
  ORAL_HISTORY: { label: '口述史', image: committee1937 },
  TOUR: { label: '纪念空间', image: memorialHall },
  EDUCATION: { label: '和平教育', image: rabeHouse }
}

const meta = computed(() => themeMap[props.activity.theme] || themeMap.MEMORY)
const statusInfo = computed(() => {
  if (props.activity.status === 'PENDING_ADMIN') return { label: '待管理员审核', className: 'status-pending' }
  if (props.activity.status === 'REJECTED') return { label: '申请已驳回', className: 'status-rejected' }
  if (props.activity.status === 'CANCELLED') return { label: '已取消', className: 'status-cancelled' }
  if (props.activity.activeNow) return { label: '活动进行中', className: 'status-active' }
  const start = new Date(props.activity.startAt).getTime()
  return start > Date.now()
    ? { label: '即将开始', className: 'status-approved' }
    : { label: '活动已结束', className: 'status-cancelled' }
})
</script>

<template>
  <article class="activity-card" :style="{ '--cover': `url(${meta.image})` }">
    <div class="activity-cover">
      <span class="theme-tag">{{ meta.label }}</span>
      <span class="status-pill" :class="statusInfo.className">{{ statusInfo.label }}</span>
    </div>
    <div class="activity-body">
      <div class="activity-meta">
        <span>{{ formatDate(activity.startAt) }} — {{ formatDate(activity.endAt) }}</span>
        <span>{{ activity.location }}</span>
      </div>
      <h3>{{ activity.title }}</h3>
      <p>{{ activity.summary }}</p>
      <div class="activity-stats">
        <span><strong>{{ activity.participantCount }}</strong> 位已通过志愿者</span>
        <span><strong>{{ activity.approvedSubmissionCount }}</strong> 条公开记录</span>
      </div>
      <div class="activity-foot">
        <span>发起：{{ activity.organizerName }}</span>
        <RouterLink :to="`/activities/${activity.id}`">查看活动详情 <span aria-hidden="true">↗</span></RouterLink>
      </div>
    </div>
  </article>
</template>

<style scoped>
.activity-card {
  display: flex;
  flex-direction: column;
  min-height: 100%;
  overflow: hidden;
  border: 1px solid var(--line-light);
  border-radius: 12px;
  background: rgba(244, 238, 232, 0.78);
  box-shadow: 0 16px 42px rgba(32, 7, 11, 0.08);
  transition: transform 0.34s var(--ease), border-color 0.3s, box-shadow 0.34s;
}

.activity-card:hover {
  transform: translateY(-5px);
  border-color: rgba(152, 17, 24, 0.36);
  box-shadow: 0 24px 58px rgba(32, 7, 11, 0.15);
}

.activity-cover {
  position: relative;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  min-height: 176px;
  padding: 15px;
  background:
    linear-gradient(180deg, rgba(20, 4, 6, 0.18), rgba(20, 4, 6, 0.72)),
    var(--cover) center / cover no-repeat;
  color: var(--lt);
}

.theme-tag {
  padding: 6px 9px;
  border: 1px solid rgba(246, 237, 231, 0.34);
  border-radius: 999px;
  background: rgba(17, 4, 6, 0.56);
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.13em;
  backdrop-filter: blur(7px);
}

.activity-cover .status-pill {
  background: rgba(17, 4, 6, 0.7);
  color: #ffdad7;
  backdrop-filter: blur(7px);
}

.activity-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 22px;
}

.activity-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 7px 15px;
  color: rgba(27, 16, 17, 0.54);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 650;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.activity-body h3 {
  margin: 14px 0 10px;
  font-family: var(--display);
  font-size: clamp(22px, 2.2vw, 29px);
  font-weight: 750;
  line-height: 1.24;
  letter-spacing: -0.025em;
}

.activity-body > p {
  flex: 1;
  color: rgba(27, 16, 17, 0.66);
  font-size: 13px;
  line-height: 1.75;
}

.activity-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
  margin-top: 18px;
  padding: 13px 0;
  border-top: 1px solid rgba(27, 16, 17, 0.11);
  border-bottom: 1px solid rgba(27, 16, 17, 0.11);
  color: rgba(27, 16, 17, 0.58);
  font-size: 11.5px;
}

.activity-stats strong {
  color: var(--red);
  font-family: var(--util);
  font-size: 15px;
}

.activity-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
  color: rgba(27, 16, 17, 0.55);
  font-size: 11px;
}

.activity-foot a {
  flex: none;
  color: var(--red);
  font-weight: 650;
}
</style>
