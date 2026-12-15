<script setup>
import PageHero from '../components/PageHero.vue'
import HistoricalPlayer from '../components/HistoricalPlayer.vue'
import surrenderImage from '../assets/images/surrender-bow.jpg'
import memorialHallImage from '../assets/images/memorial-hall.jpg'
import trumpeterImage from '../assets/images/trumpeter.jpg'

const surrenderMoments = [
  {
    date: '1945.08.15',
    short: '08.15',
    title: '日本宣布无条件投降',
    text: '日本天皇裕仁以广播《终战诏书》形式宣布接受《波茨坦公告》。消息传到中国各地，民众自发庆祝抗战胜利。'
  },
  {
    date: '1945.09.02',
    short: '09.02',
    title: '签署投降书',
    text: '日本政府代表重光葵、日本帝国大本营代表梅津美治郎在东京湾美国海军“密苏里”号战列舰上签署《日本投降书》，同盟国代表依次签字。'
  },
  {
    date: '1945.09.09',
    short: '09.09',
    title: '中国战区南京受降',
    text: '中国战区日军投降签字仪式在南京中央军校大礼堂举行。冈村宁次代表侵华日军签署投降书，何应钦代表中国战区接受投降。'
  }
]

const fullTimeline = [
  { date: '1945.07.26', title: '《波茨坦公告》发表', text: '中、美、英三国促令日本立即无条件投降，重申《开罗宣言》条件必将实施。' },
  { date: '1945.08.06 / 08.09', title: '广岛、长崎遭原子弹轰炸', text: '美国先后在广岛和长崎投下原子弹，日本战争机器遭受沉重打击。' },
  { date: '1945.08.08', title: '苏联对日宣战', text: '苏联对日宣战并出兵中国东北，中国抗日军民展开全面反攻。' },
  { date: '1945.08.15', title: '日本宣布接受投降', text: '日本天皇广播《终战诏书》，宣布接受《波茨坦公告》。' },
  { date: '1945.09.02', title: '东京湾签署投降书', text: '日本在“密苏里”号战列舰上正式签署投降书，第二次世界大战结束。' },
  { date: '1945.09.09', title: '南京中国战区受降', text: '中国战区日军投降签字仪式在南京举行，侵华日军向中国投降。' },
  { date: '1945.10.25', title: '台湾光复', text: '中国政府在台北接受日本投降，台湾及澎湖列岛重归中国版图。' }
]

const keyFigures = [
  { mark: '重', name: '重光葵', sub: 'Mamoru Shigemitsu', role: '日本外相', text: '代表日本政府在“密苏里”号战列舰上签署《日本投降书》。' },
  { mark: '梅', name: '梅津美治郎', sub: 'Yoshijirō Umezu', role: '日本帝国大本营代表', text: '代表日本帝国大本营在《日本投降书》上签字。' },
  { mark: '麦', name: '道格拉斯·麦克阿瑟', sub: 'Douglas MacArthur', role: '盟军最高统帅', text: '主持东京湾受降仪式，代表同盟国接受日本投降。' },
  { mark: '何', name: '何应钦', sub: 'He Yingqin', role: '中国战区受降代表', text: '1945年9月9日在南京代表中国战区接受侵华日军投降。' },
  { mark: '冈', name: '冈村宁次', sub: 'Yasuji Okamura', role: '侵华日军总司令', text: '作为侵华日军总司令在南京签署投降书，代表在华日军向中国投降。' }
]
</script>

<template>
  <div class="victory-page">
    <PageHero
      eyebrow="Victory · 1945.08.15"
      title="日本宣布"
      accent="无条件投降"
      :image="surrenderImage"
      description="1945年8月15日，日本宣布无条件投降。9月2日，日本在东京湾“密苏里”号战列舰上签署投降书；9月9日，中国战区日军投降签字仪式在南京举行。十四年烽火，山河重光。"
    >
      <template #actions>
        <a class="btn btn-primary" href="#moments">阅读投降关键时刻 <span aria-hidden="true">↓</span></a>
        <a class="btn btn-outline" href="#player">播放胜利影像</a>
        <RouterLink class="btn btn-outline" to="/history#victory">回看十四年抗战历程</RouterLink>
      </template>
    </PageHero>

    <section id="moments" class="section section-dark victory-moments">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">Three Days · 三个历史坐标</span>
            <h2 class="display-title">从宣布投降，<br /><span class="accent">到中国战区受降。</span></h2>
          </div>
          <p class="lead" v-reveal="100">1945年8月15日、9月2日与9月9日，分别对应日本宣布接受投降、正式签署投降书和中国战区南京受降。三个日期相连，构成日本无条件投降的完整历史过程。</p>
        </div>

        <div class="moment-grid">
          <article v-for="(item, index) in surrenderMoments" :key="item.date" class="moment-card" v-reveal="index * 90">
            <time>{{ item.short }}</time>
            <div>
              <span>{{ item.date }}</span>
              <h3>{{ item.title }}</h3>
              <p>{{ item.text }}</p>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="section section-red surrender-story">
      <div class="container story-grid">
        <div v-reveal>
          <span class="catalog">Instrument of Surrender · 投降书</span>
          <h2 class="display-title">一份文件，<br /><span style="color:#ffd0cb">结束一场世界大战。</span></h2>
          <div class="prose-block story-copy">
            <p>1945年9月2日上午，日本政府代表重光葵、日本帝国大本营代表梅津美治郎在东京湾美国海军“密苏里”号战列舰上签署《日本投降书》。同盟国代表、美国代表、中国代表、英国代表、苏联代表以及其他盟国代表依次签字。</p>
            <p>《日本投降书》宣布日本接受1945年7月26日中美英三国发表的《波茨坦公告》条款，命令日本帝国大本营、所有日本陆军部队和海军部队以及日本控制下的所有武装部队立即停止敌对行动，放下武器，并遵守盟军最高统帅发布的命令。</p>
            <p>中国是世界反法西斯战争的东方主战场，中国人民抗日战争开始时间最早、持续时间最长，为世界反法西斯战争胜利付出了巨大民族牺牲，作出了不可磨灭的历史贡献。</p>
          </div>
        </div>

        <blockquote class="document-quote" v-reveal="120">
          <span>Instrument of Surrender · 1945.09.02</span>
          <p>“We, acting by command of and in behalf of the Emperor of Japan, the Japanese Government and the Japanese Imperial General Headquarters, hereby accept the provisions set forth in the declaration issued by the heads of the Governments of the United States, China, and Great Britain on 26 July 1945 at Potsdam...”</p>
          <footer>
            <strong>译文要义</strong>
            <span>日本天皇、日本政府及日本帝国大本营，接受1945年7月26日中美英三国在波茨坦发表、后由苏联加入的公告条款，并无条件投降。</span>
          </footer>
        </blockquote>
      </div>
    </section>

    <section class="section section-paper victory-timeline">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="eyebrow">Timeline · 胜利进程</span>
            <h2 class="display-title">从《波茨坦公告》<br /><span class="accent">到台湾光复。</span></h2>
          </div>
          <p class="lead" v-reveal="100">1945年夏秋之交，战场胜利、国际协定与受降仪式相互交织，最终结束日本军国主义的侵略战争。</p>
        </div>
        <div class="victory-timeline-list">
          <article v-for="(item, index) in fullTimeline" :key="item.date" v-reveal="index * 45">
            <span class="dot"></span>
            <time>{{ item.date }}</time>
            <h3>{{ item.title }}</h3>
            <p>{{ item.text }}</p>
          </article>
        </div>
      </div>
    </section>

    <section class="section section-dark victory-people">
      <div class="container">
        <div class="section-head">
          <div v-reveal>
            <span class="catalog">Key Figures · 受降时刻</span>
            <h2 class="display-title">谁在文件上签字，<br /><span class="accent">谁见证胜利。</span></h2>
          </div>
          <p class="lead" v-reveal="100">以下人物为日本投降与中国战区受降过程中的关键参与方。记录他们的角色，是为了还原历史现场与责任归属。</p>
        </div>
        <div class="figure-grid">
          <article v-for="(person, index) in keyFigures" :key="person.name" class="figure-card" v-reveal="index * 65">
            <span class="figure-mark" aria-hidden="true">{{ person.mark }}</span>
            <span class="figure-role">{{ person.role }}</span>
            <h3>{{ person.name }} <small>{{ person.sub }}</small></h3>
            <p>{{ person.text }}</p>
          </article>
        </div>
      </div>
    </section>

    <section class="section section-paper victory-gallery">
      <div class="container gallery-layout">
        <figure v-reveal>
          <img :src="surrenderImage" alt="1945年9月9日南京中国战区日军投降签字仪式历史照片" loading="lazy" />
          <figcaption><strong>南京受降仪式</strong><span>1945.09.09 · 日方代表俯身递交降书</span></figcaption>
        </figure>
        <figure v-reveal="100">
          <img :src="memorialHallImage" alt="侵华日军南京大屠杀遇难同胞纪念馆参观者" loading="lazy" />
          <figcaption><strong>从胜利走向记忆</strong><span>铭记牺牲 · 珍爱和平</span></figcaption>
        </figure>
        <figure v-reveal="160">
          <img :src="trumpeterImage" alt="纪念馆内的号手雕塑" loading="lazy" />
          <figcaption><strong>让记忆抵达未来</strong><span>和平不是抽象词汇</span></figcaption>
        </figure>
      </div>
    </section>

    <section id="player" class="section section-dark victory-player">
      <div class="container">
        <HistoricalPlayer
          heading="抗战胜利与受降 · 站内影像"
          intro="从媒体报道与受降纪念影像中，回看胜利时刻如何被记录、保存与讲述。视频在网站内部直接播放。"
        />
      </div>
    </section>

    <section class="victory-closing">
      <div class="container closing-grid">
        <div v-reveal>
          <span class="catalog">Victory · Memory · Peace</span>
          <h2 class="display-title">胜利属于不屈的人民，<br /><span style="color:#ff7772">和平需要一代代守护。</span></h2>
        </div>
        <div v-reveal="100">
          <p>中国人民抗日战争的胜利，彻底粉碎了日本军国主义殖民奴役中国的图谋，洗刷了近代以来中国抗击外来侵略屡战屡败的民族耻辱，重新确立了中国在世界上的大国地位，开辟了中华民族伟大复兴的光明前景。</p>
          <div class="closing-actions">
            <RouterLink class="btn btn-light" to="/activities">参加和平志愿活动</RouterLink>
            <RouterLink class="btn btn-outline" to="/history">回看十四年抗战历程</RouterLink>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.victory-moments {
  padding-top: 86px;
}

.moment-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.moment-card {
  display: grid;
  grid-template-columns: 88px 1fr;
  gap: 20px;
  padding: 27px;
  border: 1px solid rgba(220, 82, 80, 0.25);
  border-radius: 11px;
  background: linear-gradient(145deg, rgba(112, 13, 20, 0.54), rgba(20, 6, 8, 0.9));
}

.moment-card time {
  color: #ff716c;
  font-family: var(--util);
  font-size: clamp(25px, 3vw, 38px);
  font-weight: 700;
  line-height: 1;
}

.moment-card span {
  color: rgba(246, 237, 231, 0.48);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 650;
  letter-spacing: 0.1em;
}

.moment-card h3 {
  margin: 7px 0 11px;
  font-family: var(--display);
  font-size: 23px;
  line-height: 1.25;
}

.moment-card p {
  color: rgba(246, 237, 231, 0.65);
  font-size: 12.5px;
  line-height: 1.72;
}

.story-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(280px, 0.72fr);
  gap: 58px;
  align-items: center;
}

.story-copy {
  margin-top: 24px;
}

.document-quote {
  padding: 32px;
  border: 1px solid rgba(246, 237, 231, 0.24);
  border-radius: 11px;
  background: rgba(25, 4, 8, 0.58);
  box-shadow: 0 26px 70px rgba(22, 2, 5, 0.26);
  backdrop-filter: blur(12px);
}

.document-quote > span {
  color: rgba(255, 217, 212, 0.62);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.document-quote > p {
  margin: 21px 0 25px;
  font-family: var(--display);
  font-size: clamp(18px, 2vw, 24px);
  font-weight: 600;
  line-height: 1.68;
}

.document-quote footer {
  padding-top: 19px;
  border-top: 1px solid rgba(246, 237, 231, 0.18);
}

.document-quote footer strong {
  display: block;
  margin-bottom: 7px;
  color: #ffc3be;
  font-family: var(--util);
  font-size: 10px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.document-quote footer span {
  color: rgba(246, 237, 231, 0.74);
  font-size: 12.5px;
  line-height: 1.75;
}

.victory-timeline-list {
  position: relative;
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0;
  border-top: 1px solid rgba(27, 16, 17, 0.16);
  border-bottom: 1px solid rgba(27, 16, 17, 0.16);
}

.victory-timeline-list article {
  position: relative;
  min-height: 290px;
  padding: 27px 16px 22px;
  border-left: 1px solid rgba(27, 16, 17, 0.11);
}

.victory-timeline-list article:first-child {
  border-left: 0;
}

.victory-timeline-list .dot {
  position: absolute;
  left: 16px;
  top: -5px;
  width: 9px;
  height: 9px;
  border: 2px solid var(--paper);
  border-radius: 50%;
  background: var(--red);
}

.victory-timeline-list time {
  color: var(--red);
  font-family: var(--util);
  font-size: 11px;
  font-weight: 700;
}

.victory-timeline-list h3 {
  margin: 28px 0 11px;
  font-family: var(--display);
  font-size: 18px;
  line-height: 1.32;
}

.victory-timeline-list p {
  color: var(--ink-muted);
  font-size: 11.5px;
  line-height: 1.68;
}

.figure-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
}

.figure-card {
  position: relative;
  min-height: 330px;
  padding: 23px;
  overflow: hidden;
  border: 1px solid rgba(220, 82, 80, 0.24);
  border-radius: 10px;
  background: linear-gradient(145deg, rgba(47, 10, 14, 0.9), rgba(17, 5, 7, 0.96));
}

.figure-mark {
  position: absolute;
  right: 8px;
  top: 28px;
  color: rgba(246, 237, 231, 0.055);
  font-family: var(--display);
  font-size: 105px;
  font-weight: 800;
  line-height: 1;
}

.figure-role {
  position: relative;
  z-index: 2;
  color: #e87872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.11em;
  text-transform: uppercase;
}

.figure-card h3 {
  position: relative;
  z-index: 2;
  margin: 36px 0 14px;
  font-family: var(--display);
  font-size: 21px;
  line-height: 1.25;
}

.figure-card h3 small {
  display: block;
  margin-top: 6px;
  color: rgba(246, 237, 231, 0.48);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 500;
  letter-spacing: 0.06em;
  text-transform: uppercase;
}

.figure-card p {
  position: relative;
  z-index: 2;
  color: rgba(246, 237, 231, 0.66);
  font-size: 12px;
  line-height: 1.72;
}

.gallery-layout {
  display: grid;
  grid-template-columns: 1.2fr 0.9fr 0.9fr;
  gap: 16px;
}

.gallery-layout figure {
  position: relative;
  min-height: 420px;
  overflow: hidden;
  border-radius: 11px;
  background: #260609;
}

.gallery-layout img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.75) contrast(1.04);
  transition: transform 0.7s var(--ease);
}

.gallery-layout figure:hover img {
  transform: scale(1.04);
}

.gallery-layout figcaption {
  position: absolute;
  left: 15px;
  right: 15px;
  bottom: 15px;
  padding: 11px 13px;
  border: 1px solid rgba(246, 237, 231, 0.22);
  border-radius: 7px;
  background: rgba(15, 4, 6, 0.78);
  color: var(--lt);
  backdrop-filter: blur(8px);
}

.gallery-layout figcaption strong {
  display: block;
  font-family: var(--display);
  font-size: 15px;
}

.gallery-layout figcaption span {
  display: block;
  margin-top: 4px;
  color: rgba(246, 237, 231, 0.6);
  font-size: 9.5px;
}

.victory-player {
  padding-top: 30px;
}

.victory-closing {
  padding: 100px 0;
  background:
    radial-gradient(circle at 88% 10%, rgba(255, 137, 130, 0.14), transparent 30%),
    linear-gradient(135deg, #3c060a 0%, #8c1017 48%, #2d0508 100%);
  color: var(--lt);
}

.closing-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.82fr);
  gap: 64px;
  align-items: end;
}

.closing-grid p {
  color: rgba(246, 237, 231, 0.76);
  font-size: 14.5px;
  line-height: 1.85;
}

.closing-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 11px;
  margin-top: 25px;
}

@media (max-width: 1050px) {
  .moment-grid,
  .figure-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .victory-timeline-list {
    grid-template-columns: repeat(4, 1fr);
  }

  .victory-timeline-list article {
    border-top: 1px solid rgba(27, 16, 17, 0.11);
  }

  .gallery-layout {
    grid-template-columns: repeat(2, 1fr);
  }

  .gallery-layout figure:first-child {
    grid-column: 1 / -1;
  }
}

@media (max-width: 800px) {
  .story-grid,
  .closing-grid {
    grid-template-columns: 1fr;
    gap: 36px;
  }

  .victory-timeline-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 620px) {
  .moment-grid,
  .figure-grid,
  .gallery-layout,
  .victory-timeline-list {
    grid-template-columns: 1fr;
  }

  .moment-card {
    grid-template-columns: 72px 1fr;
  }

  .gallery-layout figure,
  .gallery-layout figure:first-child {
    grid-column: auto;
    min-height: 320px;
  }
}
</style>
