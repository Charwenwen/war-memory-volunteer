<script setup>
import PageHero from '../components/PageHero.vue'
import HistoricalPlayer from '../components/HistoricalPlayer.vue'
import { nanjingPeople } from '../data/people'
import crossImage from '../assets/images/cross.jpg'
import committeeImage from '../assets/images/committee-1937.jpg'
import survivorsImage from '../assets/images/survivors.jpg'
import rabeHouseImage from '../assets/images/rabe-house.jpg'
import memorialHallImage from '../assets/images/memorial-hall.jpg'
import memorialSquareImage from '../assets/images/memorial-square.jpg'
import trumpeterImage from '../assets/images/trumpeter.jpg'

const eventTimeline = [
  { date: '1937.12.13', title: '南京沦陷', text: '侵华日军攻占南京。此后约六周，对手无寸铁的平民与放下武器的战俘实施大规模屠杀、强奸、纵火和劫掠。' },
  { date: '1937.12—1938.01', title: '国际安全区', text: '南京安全区国际委员会与在宁外籍人士建立安全区，尽力保护难民，并通过日记、书信、证言与影像记录暴行。' },
  { date: '1946—1948', title: '战后审判', text: '远东国际军事法庭与南京审判战犯军事法庭审理相关战争罪行，判决书、调查档案和证词构成重要法律证据。' },
  { date: '2014.02.27', title: '设立国家公祭日', text: '中国全国人大常委会通过决定，将每年12月13日设立为南京大屠杀死难者国家公祭日。' },
  { date: '2015.10.09', title: '列入世界记忆名录', text: '联合国教科文组织宣布《南京大屠杀档案》列入《世界记忆名录》，11组、18,303页文献成为人类共同记忆。' }
]

const evidenceCards = [
  {
    type: '国家档案局 · 七集档案文献',
    title: '《南京大屠杀档案选萃》',
    text: '国家档案局联合中央档案馆、中国第二历史档案馆、辽宁省档案馆、吉林省档案馆、上海市档案馆、南京市档案馆和纪念馆，以原始档案制作七集网络文献专题。',
    url: 'https://www.saac.gov.cn/zt/njdts.html',
    link: '进入原始专题 ↗'
  },
  {
    type: 'UNESCO · Memory of the World',
    title: 'Documents of Nanjing Massacre',
    text: '档案由三部分组成：1937—1938年暴行记录、战后调查与战争罪审判文件等，共11组、18,303页，2015年列入世界记忆名录。',
    url: 'https://www.unesco.org/en/memory-world/documents-nanjing-massacre',
    link: '查看 UNESCO 条目 ↗'
  },
  {
    type: 'IMTFE · 司法判决',
    title: '远东国际军事法庭判决书 · 第八章',
    text: '判决书记载：日军占领南京后的最初六周，遇难平民与战俘估计超过20万人；掩埋机构与相关组织报告超过15.5万具尸体，且未包括被焚烧或投入长江的遇难者。',
    url: 'https://www.ibiblio.org/hyperwar/PTO/IMTFE/IMTFE-8.html',
    link: '阅读判决书原文 ↗'
  },
  {
    type: 'Yale Divinity Library · 数字档案',
    title: 'Nanking Massacre Project',
    text: '耶鲁神学院图书馆整理美国传教士与在宁西方人士的日记、书信、报告和照片，提供见证南京大屠杀的第一手数字档案。',
    url: 'https://divinity-adhoc.library.yale.edu/Nanking/',
    link: '进入数字档案 ↗'
  }
]

const gallery = [
  { src: crossImage, title: '纪念十字碑', caption: '刻有 1937.12.13 与遇难者 300000', alt: '纪念馆内刻有1937.12.13和遇难者300000的纪念十字碑' },
  { src: committeeImage, title: '南京安全区国际委员会', caption: '1937.12.13，历史照片', alt: '南京安全区国际委员会部分成员历史照片' },
  { src: survivorsImage, title: '幸存者肖像墙', caption: '每一张面孔背后都是具体生命', alt: '纪念馆内的南京大屠杀幸存者肖像墙' },
  { src: rabeHouseImage, title: '约翰·拉贝故居', caption: '南京大学校园内的历史见证地', alt: '位于南京大学校内的约翰·拉贝故居' },
  { src: memorialHallImage, title: '纪念馆参观者', caption: '记忆在代际之间传递', alt: '侵华日军南京大屠杀遇难同胞纪念馆外景与参观者' },
  { src: memorialSquareImage, title: '纪念雕塑', caption: '和平不是抽象词汇', alt: '纪念馆内的纪念主题雕塑' },
  { src: trumpeterImage, title: '号手雕塑', caption: '铭记 · 警醒 · 珍视和平', alt: '纪念馆内的号手雕塑' }
]
</script>

<template>
  <div class="nanjing-page">
    <PageHero
      eyebrow="Nanjing Massacre · 1937.12.13"
      title="三十万，"
      accent="不是数字"
      :image="crossImage"
      description="1937年12月13日南京沦陷。此后约六周，侵华日军实施大规模屠杀、强奸、纵火与劫掠，三十万以上同胞遇难。这里汇集事件经过、重要人物、司法文献、世界记忆与站内影像。"
    >
      <template #actions>
        <a class="btn btn-primary" href="#event">阅读事件经过 <span aria-hidden="true">↓</span></a>
        <a class="btn btn-outline" href="#player">播放史料影像</a>
        <a class="btn btn-outline" href="#people">重要人物</a>
      </template>
    </PageHero>

    <section class="nanjing-stats">
      <div class="container stat-grid">
        <div><strong>300,000+</strong><span>遇难同胞规模</span><small>南京审判战犯军事法庭与国家档案局认定三十万以上</small></div>
        <div><strong>6 WEEKS</strong><span>大规模暴行持续</span><small>1937年12月13日起，约六周内持续发生屠杀、强奸、纵火与劫掠</small></div>
        <div><strong>11 组 · 18,303 页</strong><span>世界记忆名录档案</span><small>2015年《南京大屠杀档案》列入 UNESCO《世界记忆名录》</small></div>
        <div><strong>12.13</strong><span>国家公祭日</span><small>2014年设立，铭记历史、缅怀同胞、珍爱和平</small></div>
      </div>
    </section>

    <section id="event" class="section section-paper nanjing-event">
      <div class="container event-layout">
        <div v-reveal>
          <span class="eyebrow">The Event · 六周浩劫</span>
          <h2 class="display-title">从1937年12月13日<br /><span class="accent">开始的黑暗六周。</span></h2>
          <div class="prose-block event-prose">
            <p>1937年12月13日，侵华日军攻占南京。此后约六周，日军在南京及附近地区对手无寸铁的平民与放下武器的战俘实施大规模屠杀，并伴随大规模强奸、纵火、抢劫等严重暴行。南京城遭受空前浩劫，大量家庭破碎，城市公共秩序与人类基本伦理遭到践踏。</p>
            <p>南京审判战犯军事法庭在战后判决中认定，南京大屠杀遇难同胞总数达三十万人以上。远东国际军事法庭判决书则记载，日军占领南京后的最初六周，遇难平民与战俘估计超过二十万人；掩埋机构与相关组织报告掩埋尸体超过十五万五千具，且这一数字尚未包括被焚烧、投入长江或以其他方式处理的遇难者。</p>
            <p>不同法庭判决与档案统计因调查范围、时间和取证条件而存在口径差异，但都共同指向同一历史事实：南京大屠杀是侵华日军在南京实施的大规模、持续性的严重战争暴行。中国国家档案局、侵华日军南京大屠杀遇难同胞纪念馆与相关档案机构以“三十万以上”概括这场浩劫。</p>
          </div>
        </div>

        <div class="timeline-card" v-reveal="100">
          <span class="timeline-label">Historical Timeline</span>
          <div v-for="item in eventTimeline" :key="item.date" class="timeline-item">
            <time>{{ item.date }}</time>
            <div>
              <strong>{{ item.title }}</strong>
              <p>{{ item.text }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="section section-dark nanjing-witness">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">Witness · Rescue · Evidence</span>
            <h2 class="display-title">在黑暗中，<br /><span class="accent">有人守护，有人记录。</span></h2>
          </div>
          <p class="lead" v-reveal="100">南京安全区、金陵女子文理学院难民收容所和一批中外人士的日记、影像与报告，保存了南京大屠杀的重要一手证据。战后审判又让这些记录进入司法程序。</p>
        </div>
        <div class="witness-grid">
          <article v-for="(item, index) in [
            { code: '01', title: '南京安全区', text: '1937年11月，在宁外籍人士筹建南京安全区国际委员会，划定安全区并尽力保护中国难民。安全区不是“中立乐土”，而是在极端危险中维持人道救援的有限空间。' },
            { code: '02', title: '金陵女子文理学院', text: '明妮·魏特琳等在校园设立难民收容所，尽力保护大量妇女和儿童。程瑞芳在84天里写下3万余字日记，记录了日军暴行、难民生活与安全区见闻。' },
            { code: '03', title: '影像与书信', text: '约翰·马吉拍摄的胶片、约翰·拉贝的日记、贝德士等人的报告与书信，与中方档案、报刊报道、埋尸记录相互印证，构成多语种、多主体的证据网络。' }
          ]" :key="item.code" class="witness-card card-dark" v-reveal="index * 80">
            <span>{{ item.code }}</span>
            <h3>{{ item.title }}</h3>
            <p>{{ item.text }}</p>
          </article>
        </div>
      </div>
    </section>

    <section id="people" class="section section-paper people-section">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="eyebrow">People · 他们让真相抵达世界</span>
            <h2 class="display-title">个人良知，<br /><span class="accent">汇入人类共同记忆。</span></h2>
          </div>
          <p class="lead" v-reveal="100">写作者、救援者、摄影者、教育者与亲历者，从不同位置保存了南京大屠杀的证据。他们让数字重新拥有面孔，让历史不被遗忘。</p>
        </div>

        <div class="people-grid">
          <article
            v-for="(person, index) in nanjingPeople"
            :id="person.id"
            :key="person.id"
            class="person-card"
            :class="{ featured: index === 0 }"
            v-reveal="index * 70"
          >
            <div class="person-top">
              <span>{{ String(index + 1).padStart(2, '0') }}</span>
              <time>{{ person.years }}</time>
            </div>
            <span class="person-mark" aria-hidden="true">{{ person.mark }}</span>
            <span class="person-role">{{ person.role }}</span>
            <h3>{{ person.name }} <small>{{ person.english }}</small></h3>
            <p>{{ person.contribution }}</p>
            <div class="person-impact"><span>贡献</span><strong>{{ person.impact }}</strong></div>
            <a :href="person.link" target="_blank" rel="noopener noreferrer">{{ person.linkLabel }} ↗</a>
          </article>
        </div>
      </div>
    </section>

    <section class="section section-dark evidence-section">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">Primary Sources · 证据链</span>
            <h2 class="display-title">档案、证言与审判，<br /><span class="accent">彼此印证。</span></h2>
          </div>
          <p class="lead" v-reveal="100">南京大屠杀不是单一叙述，而是由多国档案、国际见证、战后调查与司法判决共同构成的证据链。以下资料可在原始机构页面进一步核验。</p>
        </div>
        <div class="evidence-grid">
          <article v-for="(item, index) in evidenceCards" :key="item.title" class="evidence-card card-dark" v-reveal="index * 70">
            <span class="evidence-type">{{ item.type }}</span>
            <h3>{{ item.title }}</h3>
            <p>{{ item.text }}</p>
            <a :href="item.url" target="_blank" rel="noopener noreferrer">{{ item.link }}</a>
          </article>
        </div>
      </div>
    </section>

    <section class="section section-paper gallery-section">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="eyebrow">Memorial Space · 纪念与见证</span>
            <h2 class="display-title">记住，<br /><span class="accent">是为了守护人的尊严。</span></h2>
          </div>
          <p class="lead" v-reveal="100">本页使用纪念空间、见证者和档案相关公开图片，不展示血腥影像。图片署名与许可信息见页面底部。</p>
        </div>
        <div class="gallery-grid">
          <figure v-for="(image, index) in gallery" :key="image.title" class="gallery-item" v-reveal="index * 45">
            <img :src="image.src" :alt="image.alt" loading="lazy" />
            <figcaption><span>{{ image.title }}</span><small>{{ image.caption }}</small></figcaption>
          </figure>
        </div>
      </div>
    </section>

    <section id="player" class="section section-dark player-wrap">
      <div class="container">
        <HistoricalPlayer
          heading="南京大屠杀与抗战胜利 · 站内影像"
          intro="影像在网站内部播放，可结合上方档案文字理解受降纪念、媒体报道与公共记忆的保存。"
        />
      </div>
    </section>

    <section class="section section-paper credit-section">
      <div class="container credit-layout">
        <div v-reveal>
          <span class="eyebrow">Credit · 图像与史料来源</span>
          <h2 class="display-title">来源可查，<br /><span class="accent">证据可证。</span></h2>
        </div>
        <div class="credit-list" v-reveal="100">
          <p>首屏与内页历史照片来自公开档案与 Wikimedia Commons；纪念十字碑、幸存者肖像墙、拉贝故居、安全区成员、纪念馆等图片均按原许可注明作者与协议。</p>
          <a href="https://www.saac.gov.cn/zt/njdts.html" target="_blank" rel="noopener noreferrer">国家档案局 · 南京大屠杀档案选萃 ↗</a>
          <a href="https://www.unesco.org/en/memory-world/documents-nanjing-massacre" target="_blank" rel="noopener noreferrer">UNESCO · Documents of Nanjing Massacre ↗</a>
          <a href="https://www.ibiblio.org/hyperwar/PTO/IMTFE/IMTFE-8.html" target="_blank" rel="noopener noreferrer">远东国际军事法庭判决书第八章 ↗</a>
          <a href="https://divinity-adhoc.library.yale.edu/Nanking/" target="_blank" rel="noopener noreferrer">Yale Divinity Library · Nanking Massacre Project ↗</a>
          <a href="https://www.basicbooks.com/titles/iris-chang/the-rape-of-nanking/9780465068364/" target="_blank" rel="noopener noreferrer">张纯如《The Rape of Nanking》出版信息 ↗</a>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.nanjing-stats {
  padding: 34px 0;
  background: #120506;
  color: var(--lt);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  overflow: hidden;
  border: 1px solid rgba(220, 82, 80, 0.26);
  border-radius: 11px;
}

.stat-grid > div {
  min-height: 155px;
  padding: 24px;
  border-left: 1px solid rgba(220, 82, 80, 0.22);
}

.stat-grid > div:first-child {
  border-left: 0;
}

.stat-grid strong {
  display: block;
  color: #e65a57;
  font-family: var(--util);
  font-size: clamp(24px, 2.7vw, 35px);
  font-weight: 600;
  line-height: 1.05;
}

.stat-grid span {
  display: block;
  margin-top: 10px;
  color: rgba(246, 237, 231, 0.82);
  font-size: 12px;
  font-weight: 650;
}

.stat-grid small {
  display: block;
  margin-top: 7px;
  color: rgba(246, 237, 231, 0.46);
  font-size: 10.5px;
  line-height: 1.55;
}

.event-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(300px, 0.72fr);
  gap: 58px;
  align-items: start;
}

.event-prose {
  margin-top: 24px;
}

.timeline-card {
  padding: 26px;
  border: 1px solid rgba(27, 16, 17, 0.14);
  border-radius: 11px;
  background: var(--paper-hi);
  box-shadow: 0 18px 48px rgba(32, 7, 11, 0.08);
}

.timeline-label {
  display: block;
  margin-bottom: 17px;
  color: var(--red);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.timeline-item {
  display: grid;
  grid-template-columns: 92px 1fr;
  gap: 16px;
  padding: 16px 0;
  border-top: 1px solid rgba(27, 16, 17, 0.1);
}

.timeline-item time {
  color: var(--red);
  font-family: var(--util);
  font-size: 11px;
  font-weight: 700;
}

.timeline-item strong {
  display: block;
  font-family: var(--display);
  font-size: 17px;
}

.timeline-item p {
  margin-top: 5px;
  color: var(--ink-muted);
  font-size: 12px;
  line-height: 1.65;
}

.witness-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 17px;
}

.witness-card {
  padding: 26px;
}

.witness-card > span {
  color: #e87872;
  font-family: var(--util);
  font-size: 12px;
  font-weight: 700;
}

.witness-card h3 {
  margin: 24px 0 12px;
  font-family: var(--display);
  font-size: 25px;
}

.witness-card p {
  color: rgba(246, 237, 231, 0.66);
  font-size: 12.5px;
  line-height: 1.75;
}

.people-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 17px;
}

.person-card {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 420px;
  padding: 26px;
  overflow: hidden;
  border: 1px solid rgba(220, 82, 80, 0.24);
  border-radius: 10px;
  background: linear-gradient(145deg, #291014 0%, #130708 100%);
  color: var(--lt);
  scroll-margin-top: 110px;
  transition: transform 0.34s var(--ease), border-color 0.3s, box-shadow 0.34s;
}

.person-card:hover {
  transform: translateY(-5px);
  border-color: rgba(236, 102, 97, 0.55);
  box-shadow: 0 24px 60px rgba(32, 7, 11, 0.22);
}

.person-card.featured {
  background:
    radial-gradient(circle at 88% 10%, rgba(255, 162, 155, 0.24), transparent 34%),
    linear-gradient(145deg, #901118 0%, #41070b 78%);
}

.person-top {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  color: rgba(246, 237, 231, 0.5);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 650;
  letter-spacing: 0.11em;
}

.person-mark {
  position: absolute;
  right: 13px;
  top: 42px;
  color: rgba(246, 237, 231, 0.055);
  font-family: var(--display);
  font-size: 132px;
  font-weight: 800;
  line-height: 1;
  pointer-events: none;
}

.person-role {
  position: relative;
  z-index: 2;
  margin-top: 50px;
  color: #e97872;
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.13em;
  text-transform: uppercase;
}

.person-card h3 {
  position: relative;
  z-index: 2;
  margin: 9px 0 16px;
  font-family: var(--display);
  font-size: 28px;
  line-height: 1.2;
}

.person-card h3 small {
  display: block;
  margin-top: 6px;
  color: rgba(246, 237, 231, 0.5);
  font-family: var(--util);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.07em;
  text-transform: uppercase;
}

.person-card > p {
  position: relative;
  z-index: 2;
  flex: 1;
  color: rgba(246, 237, 231, 0.69);
  font-size: 12.8px;
  line-height: 1.76;
}

.person-impact {
  position: relative;
  z-index: 2;
  margin-top: 20px;
  padding: 13px 0;
  border-top: 1px solid rgba(246, 237, 231, 0.14);
  border-bottom: 1px solid rgba(246, 237, 231, 0.14);
}

.person-impact span {
  display: block;
  margin-bottom: 5px;
  color: #e97872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.person-impact strong {
  font-family: var(--display);
  font-size: 14px;
  line-height: 1.5;
}

.person-card > a {
  position: relative;
  z-index: 2;
  width: fit-content;
  margin-top: 17px;
  padding-bottom: 3px;
  border-bottom: 1px solid rgba(246, 237, 231, 0.3);
  color: #ffd0cb;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 650;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.evidence-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 17px;
}

.evidence-card {
  display: flex;
  flex-direction: column;
  min-height: 265px;
  padding: 26px;
}

.evidence-type {
  color: #e87872;
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.evidence-card h3 {
  margin: 17px 0 12px;
  font-family: var(--display);
  font-size: 24px;
  line-height: 1.3;
}

.evidence-card p {
  flex: 1;
  color: rgba(246, 237, 231, 0.65);
  font-size: 12.5px;
  line-height: 1.75;
}

.evidence-card a {
  width: fit-content;
  margin-top: 18px;
  color: #ffc5c0;
  font-size: 11px;
  font-weight: 650;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 13px;
}

.gallery-item {
  position: relative;
  min-height: 280px;
  overflow: hidden;
  border-radius: 9px;
  background: #25080b;
}

.gallery-item:nth-child(1),
.gallery-item:nth-child(4) {
  grid-row: span 2;
  min-height: 580px;
}

.gallery-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.78) contrast(1.05);
  transition: transform 0.75s var(--ease), filter 0.5s;
}

.gallery-item:hover img {
  transform: scale(1.04);
  filter: saturate(0.92) contrast(1.03);
}

.gallery-item figcaption {
  position: absolute;
  left: 13px;
  right: 13px;
  bottom: 13px;
  padding: 10px 12px;
  border: 1px solid rgba(246, 237, 231, 0.2);
  border-radius: 7px;
  background: rgba(17, 4, 6, 0.78);
  color: var(--lt);
  backdrop-filter: blur(8px);
}

.gallery-item figcaption span {
  display: block;
  font-family: var(--display);
  font-size: 15px;
  font-weight: 650;
}

.gallery-item figcaption small {
  display: block;
  margin-top: 3px;
  color: rgba(246, 237, 231, 0.6);
  font-size: 9.5px;
}

.player-wrap {
  padding-top: 30px;
}

.credit-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.85fr) minmax(0, 1.15fr);
  gap: 60px;
  align-items: start;
}

.credit-list {
  display: grid;
  gap: 10px;
  color: var(--ink-muted);
  font-size: 13px;
  line-height: 1.75;
}

.credit-list a {
  width: fit-content;
  color: var(--red);
  font-weight: 600;
}

@media (max-width: 980px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-grid > div:nth-child(3) {
    border-left: 0;
  }

  .stat-grid > div:nth-child(3),
  .stat-grid > div:nth-child(4) {
    border-top: 1px solid rgba(220, 82, 80, 0.22);
  }

  .event-layout,
  .credit-layout {
    grid-template-columns: 1fr;
    gap: 36px;
  }

  .people-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .gallery-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .gallery-item:nth-child(1),
  .gallery-item:nth-child(4) {
    grid-row: auto;
    min-height: 320px;
  }

  .gallery-item {
    min-height: 320px;
  }
}

@media (max-width: 680px) {
  .stat-grid,
  .witness-grid,
  .people-grid,
  .evidence-grid,
  .gallery-grid {
    grid-template-columns: 1fr;
  }

  .stat-grid > div {
    border-left: 0;
    border-top: 1px solid rgba(220, 82, 80, 0.22);
  }

  .stat-grid > div:first-child {
    border-top: 0;
  }

  .timeline-item {
    grid-template-columns: 1fr;
    gap: 5px;
  }
}
</style>
