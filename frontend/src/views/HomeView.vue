<script setup>
import { onMounted, ref } from 'vue'
import ActivityCard from '../components/ActivityCard.vue'
import HistoricalPlayer from '../components/HistoricalPlayer.vue'
import { historyNodes } from '../data/history'
import { api } from '../lib/api'
import surrenderImage from '../assets/images/surrender-bow.jpg'
import crossImage from '../assets/images/cross.jpg'
import memorialImage from '../assets/images/memorial-hall.jpg'

const activities = ref([])
const activitiesLoading = ref(true)
const activitiesError = ref('')
const featuredNodes = historyNodes.filter((node) => node.featured).slice(0, 6)

const marqueeItems = [
  '1931.09.18 九一八事变',
  '十四年山河不屈',
  '1937.07.07 全民族抗战爆发',
  '1937.12.13 南京大屠杀 · 30万+遇难同胞',
  '1945.08.15 日本宣布无条件投降',
  '1945.09.09 中国战区南京受降',
  '铭记历史 · 缅怀先烈 · 珍爱和平'
]

const introMarquee = [
  '从1931到1945，中国人民历经十四年艰苦抗战，付出巨大民族牺牲，为世界反法西斯战争胜利作出重大贡献。',
  '张纯如以英文著作让南京大屠杀进入更广阔的国际视野；拉贝、马吉、魏特琳、程瑞芳等见证者留下了不可替代的记录。',
  '铭记不是延续仇恨，而是守护生命尊严、捍卫和平未来。'
]

onMounted(async () => {
  try {
    const data = await api('/api/activities')
    activities.value = Array.isArray(data) ? data.slice(0, 3) : []
  } catch (error) {
    activitiesError.value = error.message || '志愿活动加载失败'
  } finally {
    activitiesLoading.value = false
  }
})
</script>

<template>
  <div class="home-page">
    <section class="home-hero" :style="{ '--hero-image': `url(${surrenderImage})` }">
      <div class="hero-shade" aria-hidden="true"></div>
      <div class="hero-grid" aria-hidden="true"></div>
      <div class="container hero-inner">
        <div class="hero-copy">
          <span class="hero-kicker">1931—1945 · 十四年抗战记忆档案</span>
          <h1>
            <span>十四年山河不屈</span>
            <strong>让记忆抵达未来</strong>
          </h1>
          <p>从九一八事变的烽火，到南京大屠杀的沉痛记忆，再到1945年日本宣布无条件投降——循着史料、人物、档案与影像，走近不能被抹去的历史。</p>
          <div class="hero-actions">
            <RouterLink class="btn btn-primary" to="/history">走进抗战历程 <span aria-hidden="true">→</span></RouterLink>
            <RouterLink class="btn btn-outline" to="/activities">参与志愿活动</RouterLink>
          </div>
        </div>

        <div class="hero-side-card">
          <span>1945.08.15</span>
          <strong>日本宣布无条件投降</strong>
          <p>十四年烽火，山河重光。中国人民抗日战争与世界反法西斯战争迎来胜利。</p>
          <RouterLink to="/victory">进入抗战胜利专题 ↗</RouterLink>
        </div>
      </div>

      <div class="container hero-stats">
        <div><strong>14 年</strong><span>1931—1945 抗战历程</span></div>
        <div><strong>30 万+</strong><span>南京大屠杀遇难同胞</span></div>
        <div><strong>13 个</strong><span>关键历史节点</span></div>
        <div><strong>6 位</strong><span>重点人物与见证者</span></div>
      </div>
    </section>

    <section class="home-marquee" aria-label="抗日战争简介">
      <p class="sr-only">
        中国人民抗日战争从1931年九一八事变开始，至1945年日本投降结束，历时十四年。1937年12月13日南京沦陷后，
        侵华日军制造了持续约六周的南京大屠杀，三十万以上同胞遇难。张纯如、拉贝、马吉、魏特琳、程瑞芳等记录者与见证者留下了不可替代的史料。
      </p>
      <div class="marquee-row primary" aria-hidden="true">
        <div class="marquee-track left">
          <div v-for="copy in 2" :key="copy" class="marquee-group">
            <span v-for="item in marqueeItems" :key="item">{{ item }}<i>◆</i></span>
          </div>
        </div>
      </div>
      <div class="marquee-row secondary" aria-hidden="true">
        <div class="marquee-track right">
          <div v-for="copy in 2" :key="copy" class="marquee-group">
            <span v-for="item in introMarquee" :key="item">{{ item }}<i>◆</i></span>
          </div>
        </div>
      </div>
    </section>

    <section class="section section-paper home-activities">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="eyebrow">Volunteer Action · 和平行动</span>
            <h2 class="display-title">把记忆化为行动，<br /><span class="accent">让志愿活动接续历史。</span></h2>
          </div>
          <div v-reveal="100">
            <p class="lead">志愿者可报名参加已通过管理员审核的公益活动，在活动期间上传图片与评语；所有内容经组织者审核后，才会展示在对应活动页面。</p>
            <div class="activities-actions">
              <RouterLink class="btn btn-dark" to="/activities">查看全部活动</RouterLink>
              <RouterLink class="text-link" to="/register">注册志愿者或组织者 →</RouterLink>
            </div>
          </div>
        </div>

        <div v-if="activitiesLoading" class="empty-state">正在读取志愿活动...</div>
        <div v-else-if="activitiesError" class="alert alert-error">{{ activitiesError }}</div>
        <div v-else-if="!activities.length" class="empty-state">暂无已发布的活动，管理员审核通过后会显示在这里。</div>
        <div v-else class="activity-grid">
          <ActivityCard
            v-for="(activity, index) in activities"
            :key="activity.id"
            v-reveal="index * 80"
            :activity="activity"
          />
        </div>

        <div class="roles-strip" v-reveal="120">
          <div><span>01</span><strong>志愿者</strong><p>注册后申请参加活动，通过审核后在活动期间上传图片与评语。</p></div>
          <div><span>02</span><strong>组织者</strong><p>提交活动申请，管理员通过后审核报名、活动图片与评语。</p></div>
          <div><span>03</span><strong>管理员</strong><p>审核组织者提交的志愿活动，审核通过后活动才会公开展示。</p></div>
          <RouterLink to="/login">管理员入口：admin / 123 <span>↗</span></RouterLink>
        </div>
      </div>
    </section>

    <section class="section section-dark home-history">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">1931—1945 · History Journey</span>
            <h2 class="display-title">抗战历程：<br /><span class="accent">山河不屈，记忆有证。</span></h2>
          </div>
          <div v-reveal="100">
            <p class="lead">首页呈现关键节点，完整专题页对九一八事变、一·二八事变、一二·九运动、南京大屠杀与日本投降等十三个节点展开讲述，并明确重要人物、史实与史料来源。</p>
            <RouterLink class="btn btn-light history-button" to="/history">进入完整抗战历程</RouterLink>
          </div>
        </div>

        <div class="chapter-grid">
          <RouterLink
            v-for="(node, index) in featuredNodes"
            :key="node.id"
            v-reveal="index * 65"
            class="chapter-card"
            :class="{ highlight: node.id === 'nanjing' || node.id === 'victory' }"
            :to="node.id === 'nanjing' ? '/nanjing' : node.id === 'victory' ? '/victory' : `/history#${node.id}`"
          >
            <div class="chapter-top">
              <time>{{ node.date }}</time>
              <span>{{ String(index + 1).padStart(2, '0') }}</span>
            </div>
            <h3>{{ node.title }}</h3>
            <strong>{{ node.tagline }}</strong>
            <p>{{ node.summary }}</p>
            <span class="chapter-link">阅读详细史料 <i>↗</i></span>
          </RouterLink>
        </div>
      </div>
    </section>

    <section class="section section-paper nanjing-spotlight">
      <div class="container spotlight-grid">
        <div class="spotlight-media" v-reveal>
          <img :src="crossImage" alt="侵华日军南京大屠杀遇难同胞纪念馆纪念十字碑，刻有1937.12.13与遇难者300000" />
          <div class="media-caption">
            <span>1937.12.13</span>
            <strong>南京大屠杀</strong>
          </div>
        </div>
        <div class="spotlight-copy" v-reveal="120">
          <span class="eyebrow">Nanjing Massacre · 不能忘却的证词</span>
          <h2 class="display-title">三十万不是数字，<br /><span class="accent">是一个个具体的人。</span></h2>
          <div class="prose-block">
            <p>1937年12月13日南京沦陷后，侵华日军在约六周内实施大规模屠杀、强奸、纵火与劫掠，三十万以上同胞遇难。南京审判战犯军事法庭、中国国家档案局以及远东国际军事法庭判决记录，共同构成了不可抹除的证据链。</p>
            <p>张纯如、约翰·拉贝、约翰·马吉、明妮·魏特琳、程瑞芳、贝德士等人以写作、救援、影像和日记让真相被世界听见。2015年，《南京大屠杀档案》列入联合国教科文组织《世界记忆名录》。</p>
          </div>
          <div class="people-line">
            <span v-for="name in ['张纯如', '约翰·拉贝', '约翰·马吉', '明妮·魏特琳', '程瑞芳', '贝德士']" :key="name">{{ name }}</span>
          </div>
          <div class="spotlight-actions">
            <RouterLink class="btn btn-dark" to="/nanjing">进入南京大屠杀专题</RouterLink>
            <RouterLink class="text-link" to="/victory">查看抗战胜利与日本投降 →</RouterLink>
          </div>
        </div>
      </div>
    </section>

    <section class="section section-dark player-home">
      <div class="container">
        <HistoricalPlayer />
      </div>
    </section>

    <section class="victory-teaser" :style="{ '--victory-image': `url(${memorialImage})` }">
      <div class="victory-shade" aria-hidden="true"></div>
      <div class="container victory-inner">
        <div v-reveal>
          <span class="catalog">1945 · Victory & Surrender</span>
          <h2 class="display-title">十四年烽火，<br /><span style="color:#ff7772">山河重光。</span></h2>
        </div>
        <div class="victory-dates" v-reveal="100">
          <div><time>08.15</time><span>日本宣布无条件投降</span></div>
          <div><time>09.02</time><span>签署投降书</span></div>
          <div><time>09.09</time><span>南京中国战区受降</span></div>
          <RouterLink class="btn btn-light" to="/victory">进入抗战胜利专题 <span aria-hidden="true">↗</span></RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-hero {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 100vh;
  padding: 140px 0 94px;
  overflow: hidden;
  background:
    linear-gradient(90deg, rgba(16, 2, 4, 0.98) 0%, rgba(48, 5, 9, 0.92) 36%, rgba(46, 5, 9, 0.38) 68%, rgba(20, 2, 4, 0.22) 100%),
    var(--hero-image) 72% 50% / cover no-repeat,
    #190506;
  color: var(--lt);
}

.hero-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(0deg, rgba(12, 2, 4, 0.9) 0%, transparent 45%),
    linear-gradient(180deg, rgba(12, 2, 4, 0.45) 0%, transparent 18%);
}

.hero-grid {
  position: absolute;
  inset: 16px;
  border: 1px solid rgba(246, 237, 231, 0.14);
  pointer-events: none;
}

.hero-inner {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(280px, 0.52fr);
  align-items: end;
  gap: 70px;
}

.hero-copy {
  animation: heroCopyIn 1.1s var(--ease) 0.1s both;
}

.hero-kicker {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: rgba(246, 237, 231, 0.72);
  font-family: var(--util);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.19em;
  text-transform: uppercase;
}

.hero-kicker::before {
  content: "";
  width: 36px;
  height: 1px;
  background: #ef5854;
}

.hero-copy h1 {
  margin: 24px 0 24px;
  font-family: var(--display);
  font-size: clamp(54px, 7.2vw, 106px);
  font-weight: 820;
  line-height: 0.98;
  letter-spacing: -0.055em;
  text-shadow: 0 20px 70px rgba(0, 0, 0, 0.34);
}

.hero-copy h1 span,
.hero-copy h1 strong {
  display: block;
}

.hero-copy h1 span {
  color: #c9aaa5;
  font-weight: 520;
}

.hero-copy h1 strong {
  color: var(--lt);
}

.hero-copy p {
  max-width: 680px;
  color: rgba(246, 237, 231, 0.78);
  font-size: 15px;
  line-height: 1.85;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 30px;
}

.hero-side-card {
  padding: 24px;
  border: 1px solid rgba(246, 237, 231, 0.18);
  border-radius: 11px;
  background: rgba(19, 4, 7, 0.68);
  backdrop-filter: blur(14px);
  animation: heroCopyIn 1s var(--ease) 0.45s both;
}

.hero-side-card > span {
  color: #ff7772;
  font-family: var(--util);
  font-size: 25px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.hero-side-card strong {
  display: block;
  margin: 12px 0 10px;
  font-family: var(--display);
  font-size: 25px;
  line-height: 1.25;
}

.hero-side-card p {
  color: rgba(246, 237, 231, 0.68);
  font-size: 12.5px;
  line-height: 1.72;
}

.hero-side-card a {
  display: inline-block;
  margin-top: 17px;
  color: #ff9691;
  font-size: 12px;
  font-weight: 650;
}

.hero-stats {
  position: absolute;
  left: 50%;
  bottom: 30px;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  overflow: hidden;
  border: 1px solid rgba(246, 237, 231, 0.14);
  border-radius: 10px;
  background: rgba(16, 3, 5, 0.62);
  transform: translateX(-50%);
  backdrop-filter: blur(12px);
}

.hero-stats div {
  padding: 16px 20px;
  border-left: 1px solid rgba(246, 237, 231, 0.12);
}

.hero-stats div:first-child {
  border-left: 0;
}

.hero-stats strong {
  display: block;
  font-family: var(--util);
  font-size: 20px;
  font-weight: 650;
}

.hero-stats span {
  display: block;
  margin-top: 5px;
  color: rgba(246, 237, 231, 0.5);
  font-size: 9.5px;
  font-weight: 650;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.home-marquee {
  position: relative;
  z-index: 3;
  overflow: hidden;
  border-top: 1px solid rgba(238, 86, 83, 0.26);
  border-bottom: 1px solid rgba(238, 86, 83, 0.26);
}

.marquee-row {
  overflow: hidden;
  white-space: nowrap;
}

.marquee-row.primary {
  padding: 16px 0;
  background: linear-gradient(90deg, #340508, #9e121a 43%, #690c11 70%, #340508);
  color: var(--lt);
}

.marquee-row.secondary {
  padding: 12px 0;
  background: var(--paper);
  color: var(--ink);
}

.marquee-track {
  display: flex;
  width: max-content;
}

.marquee-track.left {
  animation: marqueeLeft 34s linear infinite;
}

.marquee-track.right {
  animation: marqueeRight 41s linear infinite;
}

.home-marquee:hover .marquee-track {
  animation-play-state: paused;
}

.marquee-group {
  display: flex;
  flex: none;
  align-items: center;
}

.marquee-group > span {
  display: inline-flex;
  align-items: center;
  gap: 28px;
  padding-right: 28px;
  font-family: var(--display);
  font-size: 15px;
  font-weight: 650;
}

.marquee-group i {
  color: #ff6c67;
  font-family: var(--body);
  font-size: 7px;
  font-style: normal;
}

.secondary .marquee-group > span {
  color: rgba(27, 16, 17, 0.7);
  font-family: var(--body);
  font-size: 12px;
  font-weight: 500;
}

.secondary .marquee-group i {
  color: var(--red);
}

.activities-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 18px;
  margin-top: 22px;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.roles-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr) auto;
  align-items: center;
  gap: 18px;
  margin-top: 26px;
  padding: 22px 24px;
  border: 1px solid rgba(27, 16, 17, 0.14);
  border-radius: 11px;
  background: rgba(244, 238, 232, 0.5);
}

.roles-strip > div {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 3px 10px;
}

.roles-strip > div > span {
  grid-row: span 2;
  color: var(--red);
  font-family: var(--util);
  font-size: 12px;
  font-weight: 700;
}

.roles-strip strong {
  font-family: var(--display);
  font-size: 16px;
}

.roles-strip p {
  color: var(--ink-muted);
  font-size: 11.5px;
  line-height: 1.55;
}

.roles-strip > a {
  padding: 10px 13px;
  border: 1px solid rgba(152, 17, 24, 0.3);
  border-radius: 8px;
  color: var(--red);
  font-size: 11.5px;
  font-weight: 650;
}

.history-button {
  margin-top: 22px;
}

.chapter-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.chapter-card {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 320px;
  padding: 24px;
  overflow: hidden;
  border: 1px solid rgba(246, 237, 231, 0.12);
  border-radius: 11px;
  background: linear-gradient(145deg, rgba(46, 9, 13, 0.82), rgba(15, 5, 7, 0.9));
  transition: transform 0.34s var(--ease), border-color 0.3s, background 0.3s;
}

.chapter-card:hover {
  transform: translateY(-5px);
  border-color: rgba(238, 89, 85, 0.42);
  background: linear-gradient(145deg, rgba(111, 13, 20, 0.8), rgba(23, 6, 9, 0.95));
}

.chapter-card.highlight {
  border-color: rgba(238, 89, 85, 0.3);
  background:
    radial-gradient(circle at 88% 9%, rgba(255, 142, 135, 0.16), transparent 34%),
    linear-gradient(145deg, rgba(117, 13, 20, 0.86), rgba(28, 6, 9, 0.96));
}

.chapter-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: rgba(246, 237, 231, 0.54);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.chapter-top span {
  color: #e97872;
}

.chapter-card h3 {
  margin: 26px 0 7px;
  font-family: var(--display);
  font-size: clamp(25px, 2.4vw, 32px);
  line-height: 1.18;
}

.chapter-card > strong {
  color: #ea8a84;
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.chapter-card p {
  flex: 1;
  margin-top: 15px;
  color: rgba(246, 237, 231, 0.64);
  font-size: 12.5px;
  line-height: 1.72;
}

.chapter-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 21px;
  padding-top: 13px;
  border-top: 1px solid rgba(246, 237, 231, 0.11);
  color: rgba(246, 237, 231, 0.86);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.chapter-link i {
  color: #ee7772;
  font-size: 13px;
  font-style: normal;
}

.spotlight-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  align-items: center;
  gap: 64px;
}

.spotlight-media {
  position: relative;
  min-height: 600px;
  overflow: hidden;
  border-radius: 12px;
  box-shadow: 0 30px 80px rgba(30, 6, 10, 0.22);
}

.spotlight-media img {
  width: 100%;
  height: 100%;
  min-height: 600px;
  object-fit: cover;
  filter: saturate(0.72) contrast(1.04);
}

.media-caption {
  position: absolute;
  left: 22px;
  bottom: 22px;
  display: flex;
  flex-direction: column;
  padding: 14px 16px;
  border: 1px solid rgba(246, 237, 231, 0.26);
  border-radius: 8px;
  background: rgba(18, 4, 7, 0.78);
  color: var(--lt);
  backdrop-filter: blur(10px);
}

.media-caption span {
  color: #f07873;
  font-family: var(--util);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.media-caption strong {
  margin-top: 4px;
  font-family: var(--display);
  font-size: 22px;
}

.spotlight-copy .display-title {
  margin: 15px 0 24px;
}

.people-line {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 24px 0 4px;
}

.people-line span {
  padding: 7px 10px;
  border: 1px solid rgba(27, 16, 17, 0.16);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.32);
  color: var(--ink-soft);
  font-family: var(--display);
  font-size: 13px;
  font-weight: 650;
}

.spotlight-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 20px;
  margin-top: 26px;
}

.player-home {
  padding-top: 40px;
}

.victory-teaser {
  position: relative;
  padding: 110px 0;
  overflow: hidden;
  background: var(--victory-image) 62% 48% / cover no-repeat;
  color: var(--lt);
}

.victory-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(18, 3, 5, 0.96) 0%, rgba(62, 7, 12, 0.84) 46%, rgba(21, 3, 6, 0.5) 100%),
    linear-gradient(0deg, rgba(16, 3, 5, 0.72), transparent 50%);
}

.victory-inner {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 50px;
}

.victory-inner .display-title {
  margin-top: 16px;
}

.victory-dates {
  display: grid;
  grid-template-columns: repeat(3, auto);
  gap: 18px;
  align-items: end;
}

.victory-dates div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.victory-dates time {
  color: #ff7772;
  font-family: var(--util);
  font-size: 26px;
  font-weight: 700;
}

.victory-dates span {
  max-width: 120px;
  color: rgba(246, 237, 231, 0.66);
  font-size: 10.5px;
  line-height: 1.45;
}

.victory-dates .btn {
  grid-column: 1 / -1;
  margin-top: 12px;
}

@keyframes heroCopyIn {
  from { opacity: 0; transform: translateY(26px); filter: blur(7px); }
  to { opacity: 1; transform: none; filter: blur(0); }
}

@keyframes marqueeLeft {
  from { transform: translate3d(0, 0, 0); }
  to { transform: translate3d(-50%, 0, 0); }
}

@keyframes marqueeRight {
  from { transform: translate3d(-50%, 0, 0); }
  to { transform: translate3d(0, 0, 0); }
}

@media (max-width: 1050px) {
  .home-hero {
    display: block;
    min-height: auto;
    padding: 126px 0 38px;
  }

  .hero-inner {
    grid-template-columns: 1fr;
    align-items: start;
  }

  .hero-stats {
    position: static;
    margin-top: 38px;
    transform: none;
  }

  .hero-side-card {
    max-width: 430px;
  }

  .activity-grid,
  .chapter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .roles-strip {
    grid-template-columns: 1fr 1fr;
  }

  .roles-strip > a {
    grid-column: 1 / -1;
  }

  .spotlight-grid {
    grid-template-columns: 1fr;
  }

  .spotlight-media,
  .spotlight-media img {
    min-height: 460px;
    max-height: 560px;
  }

  .victory-inner {
    display: block;
  }

  .victory-dates {
    margin-top: 38px;
  }
}

@media (max-width: 760px) {
  .home-hero {
    padding: 118px 0 42px;
    background-position: 76% 50%;
  }

  .hero-grid {
    inset: 10px;
  }

  .hero-inner {
    gap: 34px;
  }

  .hero-copy h1 {
    font-size: clamp(44px, 13vw, 64px);
  }

  .hero-copy p {
    font-size: 13.5px;
  }

  .hero-side-card {
    display: none;
  }

  .hero-stats {
    grid-template-columns: repeat(2, 1fr);
    margin-top: 34px;
  }

  .hero-stats div:nth-child(3) {
    border-left: 0;
    border-top: 1px solid rgba(246, 237, 231, 0.12);
  }

  .hero-stats div:nth-child(4) {
    border-top: 1px solid rgba(246, 237, 231, 0.12);
  }

  .activity-grid,
  .chapter-grid {
    grid-template-columns: 1fr;
  }

  .roles-strip {
    grid-template-columns: 1fr;
  }

  .roles-strip > a {
    grid-column: auto;
  }

  .spotlight-media,
  .spotlight-media img {
    min-height: 370px;
  }

  .victory-dates {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .victory-dates div {
    display: grid;
    grid-template-columns: 72px 1fr;
    align-items: center;
  }

  .victory-dates span {
    max-width: none;
  }
}
</style>
