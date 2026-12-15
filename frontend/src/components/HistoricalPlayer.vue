<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { historicalMedia } from '../data/media'

const props = defineProps({
  items: {
    type: Array,
    default: () => historicalMedia
  },
  heading: {
    type: String,
    default: '站内史料播放器'
  },
  intro: {
    type: String,
    default: '在网站内部直接播放经授权的历史影像资料，播放过程中不会跳转至外部站点。'
  }
})

const videoRef = ref(null)
const activeId = ref(props.items[0]?.id || '')
const hasStarted = ref(false)
const playbackError = ref('')
const activeItem = computed(() => props.items.find((item) => item.id === activeId.value) || props.items[0])

async function startPlayback() {
  playbackError.value = ''
  const video = videoRef.value
  if (!video) return
  try {
    await video.play()
    hasStarted.value = true
  } catch {
    playbackError.value = '浏览器未允许自动开始播放，请使用播放器下方的播放按钮。'
  }
}

function selectItem(id) {
  activeId.value = id
  hasStarted.value = false
  playbackError.value = ''
}

watch(activeId, async () => {
  await nextTick()
  if (videoRef.value) videoRef.value.load()
})
</script>

<template>
  <section class="player-section" aria-labelledby="player-title">
    <div class="player-head">
      <div>
        <span class="eyebrow">Archive Film · Internal Player</span>
        <h2 id="player-title">{{ heading }}</h2>
      </div>
      <p>{{ intro }}</p>
    </div>

    <div class="player-layout">
      <div class="player-frame">
        <div class="video-wrap">
          <video
            ref="videoRef"
            :poster="activeItem.poster"
            :aria-label="activeItem.title"
            controls
            playsinline
            preload="metadata"
            @play="hasStarted = true"
            @error="playbackError = '当前浏览器无法播放该视频，请检查网络或更换 Chrome / Edge。'"
          >
            <source :src="activeItem.src" :type="activeItem.type" />
          </video>
          <button
            v-if="!hasStarted"
            class="custom-play"
            type="button"
            :aria-label="`播放：${activeItem.title}`"
            @click="startPlayback"
          >
            <span aria-hidden="true"></span>
            <strong>播放站内史料</strong>
          </button>
          <span class="player-badge">史料影像 · 站内播放</span>
        </div>
        <p v-if="playbackError" class="alert alert-error player-error">{{ playbackError }}</p>
        <div class="player-caption">
          <div>
            <strong>{{ activeItem.title }}</strong>
            <span>{{ activeItem.subtitle }}</span>
          </div>
          <a :href="activeItem.sourceUrl" target="_blank" rel="noopener noreferrer">查看影像许可与来源 ↗</a>
        </div>
      </div>

      <aside class="player-aside">
        <div v-if="items.length > 1" class="media-list">
          <button
            v-for="item in items"
            :key="item.id"
            type="button"
            :class="{ active: item.id === activeId }"
            @click="selectItem(item.id)"
          >
            <span>{{ item.subtitle }}</span>
            <strong>{{ item.title }}</strong>
          </button>
        </div>
        <div class="media-note">
          <span class="note-label">影像说明</span>
          <p>{{ activeItem.description }}</p>
        </div>
        <div class="media-note">
          <span class="note-label">版权信息</span>
          <p>{{ activeItem.credit }}</p>
        </div>
        <div class="viewing-tip">
          <span>观看提示</span>
          <p>建议先阅读本站南京大屠杀与抗战胜利专题，再结合影像中的时间、人物、仪式与媒体报道进行史料互证。</p>
        </div>
      </aside>
    </div>
  </section>
</template>

<style scoped>
.player-section {
  padding: clamp(30px, 5vw, 58px);
  border: 1px solid rgba(246, 237, 231, 0.14);
  border-radius: 16px;
  background:
    radial-gradient(circle at 90% 8%, rgba(216, 61, 64, 0.18), transparent 30%),
    linear-gradient(145deg, #21070a 0%, #110506 100%);
  color: var(--lt);
  box-shadow: var(--shadow);
}

.player-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 36px;
  margin-bottom: 28px;
}

.player-head .eyebrow {
  color: #e97872;
}

.player-head h2 {
  margin-top: 10px;
  font-family: var(--display);
  font-size: clamp(28px, 3.4vw, 44px);
  line-height: 1.15;
  letter-spacing: -0.025em;
}

.player-head p {
  max-width: 420px;
  color: var(--lt-muted);
  font-size: 13px;
  line-height: 1.75;
}

.player-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(250px, 0.72fr);
  gap: 24px;
}

.player-frame {
  min-width: 0;
}

.video-wrap {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(246, 237, 231, 0.13);
  border-radius: 11px;
  background: #050304;
  aspect-ratio: 16 / 9;
}

.video-wrap video {
  width: 100%;
  height: 100%;
  object-fit: contain;
  background: #050304;
}

.custom-play {
  position: absolute;
  left: 50%;
  top: 50%;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 12px 18px 12px 13px;
  border: 1px solid rgba(246, 237, 231, 0.5);
  border-radius: 999px;
  background: rgba(17, 4, 6, 0.72);
  color: var(--lt);
  transform: translate(-50%, -50%);
  backdrop-filter: blur(9px);
  transition: background 0.25s, color 0.25s, transform 0.25s;
}

.custom-play:hover {
  background: var(--red-hi);
  border-color: var(--red-hi);
  transform: translate(-50%, -50%) scale(1.03);
}

.custom-play span {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--lt);
  color: var(--ink);
}

.custom-play span::before {
  content: "";
  width: 0;
  height: 0;
  margin-left: 3px;
  border-top: 7px solid transparent;
  border-bottom: 7px solid transparent;
  border-left: 11px solid currentColor;
}

.custom-play strong {
  font-size: 13px;
  font-weight: 650;
}

.player-badge {
  position: absolute;
  left: 14px;
  top: 14px;
  padding: 6px 9px;
  border: 1px solid rgba(246, 237, 231, 0.24);
  border-radius: 999px;
  background: rgba(17, 4, 6, 0.68);
  color: rgba(246, 237, 231, 0.78);
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.13em;
  pointer-events: none;
  backdrop-filter: blur(7px);
}

.player-error {
  margin-top: 10px;
}

.player-caption {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding-top: 14px;
}

.player-caption div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.player-caption strong {
  font-family: var(--display);
  font-size: 17px;
}

.player-caption span {
  color: rgba(246, 237, 231, 0.5);
  font-family: var(--util);
  font-size: 9.5px;
  font-weight: 650;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.player-caption a {
  flex: none;
  color: #f28a85;
  font-size: 11px;
}

.player-aside {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.media-list {
  display: grid;
  gap: 6px;
}

.media-list button {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px;
  border: 1px solid var(--line-dark);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  color: var(--lt);
  text-align: left;
}

.media-list button.active {
  border-color: rgba(241, 100, 96, 0.5);
  background: rgba(142, 16, 23, 0.28);
}

.media-list span {
  color: #e87872;
  font-family: var(--util);
  font-size: 8.5px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.media-list strong {
  font-family: var(--display);
  font-size: 14px;
}

.media-note,
.viewing-tip {
  padding: 15px;
  border: 1px solid rgba(246, 237, 231, 0.11);
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.03);
}

.media-note .note-label,
.viewing-tip span {
  display: block;
  margin-bottom: 7px;
  color: #e87872;
  font-family: var(--util);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.media-note p,
.viewing-tip p {
  color: rgba(246, 237, 231, 0.66);
  font-size: 12px;
  line-height: 1.7;
}

.viewing-tip {
  margin-top: auto;
  border-color: rgba(216, 61, 64, 0.26);
  background: rgba(142, 16, 23, 0.2);
}

@media (max-width: 900px) {
  .player-head {
    display: block;
  }

  .player-head p {
    margin-top: 15px;
  }

  .player-layout {
    grid-template-columns: 1fr;
  }

  .player-caption {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 560px) {
  .player-section {
    padding: 20px;
    border-radius: 12px;
  }

  .custom-play {
    padding: 9px 13px 9px 9px;
  }

  .custom-play span {
    width: 30px;
    height: 30px;
  }

  .custom-play strong {
    font-size: 11px;
  }
}
</style>
