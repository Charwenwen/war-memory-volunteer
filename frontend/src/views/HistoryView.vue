<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { historyNodes } from '../data/history'
import memorialHall from '../assets/images/memorial-hall.jpg'
import PageHero from '../components/PageHero.vue'

const activeId = ref(historyNodes[0].id)
let observer = null

onMounted(() => {
  if (!('IntersectionObserver' in window)) return
  observer = new IntersectionObserver((entries) => {
    const visible = entries
      .filter((entry) => entry.isIntersecting)
      .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0]
    if (visible) activeId.value = visible.target.id
  }, { rootMargin: '-18% 0px -64% 0px', threshold: [0.05, 0.2, 0.5] })
  document.querySelectorAll('.history-node').forEach((el) => observer.observe(el))
})

onBeforeUnmount(() => observer?.disconnect())
</script>

<template>
  <div class="history-page">
    <PageHero
      eyebrow="History Journey · 1931—1945"
      title="十四年山河不屈"
      accent="抗战历程"
      description="从九一八事变到日本投降，十三个关键历史节点串联起中国人民抗日战争由局部抗战走向全民族抗战、由战略防御走向最后胜利的完整进程。"
      :image="memorialHall"
    >
      <template #actions>
        <a class="btn btn-primary" href="#mukden">从九一八事变开始阅读 <span aria-hidden="true">↓</span></a>
        <RouterLink class="btn btn-outline" to="/nanjing">进入南京大屠杀专题</RouterLink>
      </template>
    </PageHero>

    <section class="history-overview section section-dark">
      <div class="container overview-grid">
        <div v-reveal>
          <span class="catalog">Read With Sources</span>
          <h2 class="display-title">读事件，也读<br /><span class="accent">人物与证据。</span></h2>
        </div>
        <div class="prose-block" v-reveal="100">
          <p>本页每个节点均包含事件经过、关键人物、核心史实、历史意义与延伸史料。对九一八事变、一·二八事变、一二·九运动、南京大屠杀及日本投降等节点，页面进行了重点展开。</p>
          <p>阅读历史时应区分史实、评价与记忆。我们尽量用明确的时间、地点、人物和来源组织内容，避免用情绪化口号替代证据。</p>
        </div>
      </div>
    </section>

    <section class="history-body section section-paper">
      <div class="container history-layout">
        <aside class="history-nav" aria-label="抗战历程节点目录">
          <span class="nav-title">节点目录</span>
          <a
            v-for="(node, index) in historyNodes"
            :key="node.id"
            :href="`#${node.id}`"
            :class="{ active: activeId === node.id, highlight: node.id === 'nanjing' || node.id === 'victory' }"
          >
            <span>{{ String(index + 1).padStart(2, '0') }}</span>
            <div><time>{{ node.date }}</time><strong>{{ node.title }}</strong></div>
          </a>
        </aside>

        <div class="history-list">
          <article
            v-for="(node, index) in historyNodes"
            :id="node.id"
            :key="node.id"
            class="history-node"
            :class="{ featured: node.featured, nanjing: node.id === 'nanjing' }"
          >
            <header class="node-head" v-reveal>
              <div class="node-index">
                <span>{{ String(index + 1).padStart(2, '0') }}</span>
                <time>{{ node.date }}</time>
              </div>
              <div>
                <span class="node-tagline">{{ node.tagline }}</span>
                <h2>{{ node.title }}</h2>
              </div>
            </header>

            <div class="node-summary" v-reveal="70">
              {{ node.summary }}
            </div>

            <div class="node-content">
              <div class="node-story" v-reveal="90">
                <h3>事件经过与历史背景</h3>
                <div class="prose-block">
                  <p v-for="(paragraph, pIndex) in node.details" :key="pIndex">{{ paragraph }}</p>
                </div>
              </div>

              <aside class="node-facts" v-reveal="140">
                <div class="facts-card">
                  <span class="facts-label">Key Facts / 核心史实</span>
                  <dl>
                    <div v-for="fact in node.facts" :key="fact.label">
                      <dt>{{ fact.label }}</dt>
                      <dd>{{ fact.value }}</dd>
                    </div>
                  </dl>
                </div>
              </aside>
            </div>

            <div class="node-lower">
              <div class="people-box" v-reveal="80">
                <span class="lower-label">重要人物与群体</span>
                <ul>
                  <li v-for="person in node.people" :key="person">{{ person }}</li>
                </ul>
              </div>
              <div class="significance-box" v-reveal="120">
                <span class="lower-label">历史意义</span>
                <p>{{ node.significance }}</p>
              </div>
            </div>

            <div class="node-footer" v-reveal="80">
              <div class="source-list">
                <a
                  v-for="source in node.sources"
                  :key="source.label"
                  class="source-link"
                  :href="source.url"
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  {{ source.label }}
                </a>
              </div>
              <div class="node-actions">
                <RouterLink v-if="node.id === 'nanjing'" class="btn btn-primary btn-small" to="/nanjing">进入南京大屠杀专题</RouterLink>
                <RouterLink v-if="node.id === 'victory'" class="btn btn-primary btn-small" to="/victory">进入抗战胜利专题</RouterLink>
                <RouterLink class="btn btn-dark btn-small" to="/activities">参加和平志愿活动</RouterLink>
              </div>
            </div>
          </article>

          <article id="sources" class="history-node source-roundup">
            <header class="node-head">
              <div class="node-index"><span>13</span><time>SOURCES</time></div>
              <div>
                <span class="node-tagline">Evidence · Film · Archive</span>
                <h2>史料索引与站内影像</h2>
              </div>
            </header>
            <div class="roundup-grid">
              <div class="prose-block">
                <p>抗战历史的严肃表达离不开可核验的档案。推荐结合国家档案局《南京大屠杀档案选萃专题》、UNESCO《世界记忆名录》条目、远东国际军事法庭判决书、耶鲁神学院南京大屠杀项目以及张纯如著作出版信息进行延伸阅读。</p>
              </div>
              <div class="roundup-links">
                <a class="source-link" href="https://www.saac.gov.cn/zt/njdts.html" target="_blank" rel="noopener noreferrer">国家档案局 · 南京大屠杀档案选萃</a>
                <a class="source-link" href="https://www.unesco.org/en/memory-world/documents-nanjing-massacre" target="_blank" rel="noopener noreferrer">UNESCO · Documents of Nanjing Massacre</a>
                <a class="source-link" href="https://www.ibiblio.org/hyperwar/PTO/IMTFE/IMTFE-8.html" target="_blank" rel="noopener noreferrer">IMTFE Judgment · Chapter VIII</a>
                <a class="source-link" href="https://divinity-adhoc.library.yale.edu/Nanking/" target="_blank" rel="noopener noreferrer">Yale Divinity Library · Nanking Massacre Project</a>
              </div>
            </div>
            <div class="node-actions">
              <RouterLink class="btn btn-primary" to="/nanjing#player">打开站内史料播放器</RouterLink>
              <RouterLink class="btn btn-dark" to="/victory#player">观看日本投降专题影像</RouterLink>
            </div>
          </article>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.overview-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 0.95fr);
  gap: 70px;
  align-items: end;
}

.overview-grid .display-title {
  margin-top: 16px;
}

.history-layout {
  display: grid;
  grid-template-columns: 250px minmax(0, 1fr);
  gap: 42px;
  align-items: start;
}

.history-nav {
  position: sticky;
  top: 96px;
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 15px;
  border: 1px solid rgba(27, 16, 17, 0.13);
  border-radius: 11px;
  background: rgba(244, 238, 232, 0.72);
  backdrop-filter: blur(10px);
}

.nav-title {
  padding: 5px 9px 12px;
  color: var(--red);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.history-nav a {
  display: grid;
  grid-template-columns: 24px 1fr;
  gap: 8px;
  padding: 9px;
  border-radius: 7px;
  color: rgba(27, 16, 17, 0.62);
  transition: background 0.25s, color 0.25s, transform 0.25s;
}

.history-nav a:hover {
  background: rgba(142, 16, 23, 0.08);
  color: var(--ink);
  transform: translateX(2px);
}

.history-nav a.active {
  background: var(--ink);
  color: var(--lt);
}

.history-nav a.highlight:not(.active) {
  color: var(--red);
}

.history-nav a > span {
  color: var(--red);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
}

.history-nav a.active > span {
  color: #f07a74;
}

.history-nav time {
  display: block;
  font-family: var(--util);
  font-size: 9px;
  letter-spacing: 0.07em;
  opacity: 0.68;
}

.history-nav strong {
  display: block;
  margin-top: 2px;
  font-family: var(--display);
  font-size: 13px;
  line-height: 1.3;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 26px;
}

.history-node {
  padding: clamp(26px, 4vw, 48px);
  border: 1px solid rgba(27, 16, 17, 0.14);
  border-radius: 13px;
  background: rgba(244, 238, 232, 0.72);
  box-shadow: 0 18px 48px rgba(36, 8, 12, 0.07);
  scroll-margin-top: 110px;
}

.history-node.featured {
  border-top: 3px solid var(--red);
}

.history-node.nanjing {
  background:
    radial-gradient(circle at 93% 5%, rgba(142, 16, 23, 0.12), transparent 28%),
    rgba(247, 241, 236, 0.88);
}

.node-head {
  display: grid;
  grid-template-columns: 88px 1fr;
  gap: 24px;
  align-items: start;
}

.node-index {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 5px;
}

.node-index span {
  color: var(--red);
  font-family: var(--util);
  font-size: 28px;
  font-weight: 750;
  line-height: 1;
}

.node-index time {
  color: rgba(27, 16, 17, 0.55);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 650;
  letter-spacing: 0.06em;
}

.node-tagline {
  color: var(--red);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.15em;
  text-transform: uppercase;
}

.node-head h2 {
  margin-top: 6px;
  font-family: var(--display);
  font-size: clamp(34px, 4.3vw, 56px);
  line-height: 1.08;
  letter-spacing: -0.04em;
}

.node-summary {
  margin: 26px 0 30px 112px;
  padding: 17px 19px;
  border-left: 3px solid var(--red);
  background: rgba(142, 16, 23, 0.055);
  color: var(--ink-soft);
  font-family: var(--display);
  font-size: clamp(17px, 1.8vw, 22px);
  font-weight: 650;
  line-height: 1.68;
}

.node-content {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(250px, 0.65fr);
  gap: 34px;
}

.node-story h3 {
  margin-bottom: 13px;
  color: var(--red);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.facts-card {
  padding: 22px;
  border: 1px solid rgba(27, 16, 17, 0.15);
  border-radius: 10px;
  background: var(--paper-hi);
}

.facts-label,
.lower-label {
  display: block;
  color: var(--red);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.15em;
  text-transform: uppercase;
}

.facts-card dl {
  margin-top: 13px;
}

.facts-card dl > div {
  padding: 12px 0;
  border-top: 1px solid rgba(27, 16, 17, 0.1);
}

.facts-card dt {
  color: rgba(27, 16, 17, 0.5);
  font-size: 10px;
  font-weight: 650;
}

.facts-card dd {
  margin-top: 5px;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.55;
}

.node-lower {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-top: 26px;
}

.people-box,
.significance-box {
  padding: 21px;
  border: 1px solid rgba(27, 16, 17, 0.13);
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.28);
}

.people-box ul {
  display: grid;
  gap: 8px;
  margin-top: 13px;
  list-style: none;
}

.people-box li {
  display: flex;
  gap: 9px;
  color: var(--ink-soft);
  font-size: 12.5px;
  line-height: 1.65;
}

.people-box li::before {
  content: "";
  flex: none;
  width: 18px;
  height: 1px;
  margin-top: 0.8em;
  background: var(--red);
}

.significance-box p {
  margin-top: 13px;
  color: var(--ink-soft);
  font-size: 13.5px;
  line-height: 1.78;
}

.node-footer {
  margin-top: 26px;
  padding-top: 22px;
  border-top: 1px solid rgba(27, 16, 17, 0.12);
}

.node-footer .source-list {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.node-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.source-roundup {
  background:
    radial-gradient(circle at 90% 8%, rgba(142, 16, 23, 0.13), transparent 28%),
    var(--paper-hi);
}

.roundup-grid {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 36px;
  margin-top: 28px;
}

.roundup-links {
  display: grid;
  gap: 8px;
}

@media (max-width: 980px) {
  .overview-grid {
    grid-template-columns: 1fr;
    gap: 28px;
  }

  .history-layout {
    grid-template-columns: 1fr;
  }

  .history-nav {
    position: static;
    display: flex;
    flex-direction: row;
    overflow-x: auto;
    gap: 5px;
    padding: 10px;
  }

  .nav-title {
    display: none;
  }

  .history-nav a {
    flex: none;
    min-width: 145px;
  }
}

@media (max-width: 720px) {
  .history-node {
    padding: 23px 18px;
  }

  .node-head {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .node-index {
    flex-direction: row;
    align-items: center;
    gap: 12px;
  }

  .node-index span {
    font-size: 22px;
  }

  .node-summary {
    margin: 20px 0 24px;
    padding: 14px;
    font-size: 17px;
  }

  .node-content,
  .node-lower,
  .roundup-grid {
    grid-template-columns: 1fr;
  }

  .node-footer .source-list {
    grid-template-columns: 1fr;
  }
}
</style>
