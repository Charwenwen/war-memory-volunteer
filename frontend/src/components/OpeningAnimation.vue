<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import surrenderImage from '../assets/images/surrender-bow.jpg'

const props = defineProps({
  manual: { type: Boolean, default: false }
})
const emit = defineEmits(['finish'])
const leaving = ref(false)
const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
let finishTimer = null
let removeTimer = null

function finish() {
  if (leaving.value) return
  leaving.value = true
  window.clearTimeout(finishTimer)
  removeTimer = window.setTimeout(() => emit('finish'), reduceMotion ? 20 : 720)
}

function onKeydown(event) {
  if (event.key === 'Escape' || event.key === ' ') {
    event.preventDefault()
    finish()
  }
}

onMounted(() => {
  document.addEventListener('keydown', onKeydown)
  finishTimer = window.setTimeout(finish, reduceMotion ? 500 : 5350)
})

onBeforeUnmount(() => {
  document.removeEventListener('keydown', onKeydown)
  window.clearTimeout(finishTimer)
  window.clearTimeout(removeTimer)
})
</script>

<template>
  <div
    class="opening"
    :class="{ leaving, manual }"
    role="dialog"
    aria-modal="true"
    aria-label="开场动画：1945年日本宣布无条件投降"
  >
    <div class="opening-image" aria-hidden="true">
      <img :src="surrenderImage" alt="" />
    </div>
    <div class="opening-veil" aria-hidden="true"></div>
    <div class="opening-grid" aria-hidden="true"></div>
    <div class="scan-line" aria-hidden="true"></div>

    <div class="opening-hud top" aria-hidden="true">
      <span><i></i>Archive Opening · 1931—1945</span>
      <span>Surrender & Victory</span>
    </div>

    <div class="opening-year" aria-hidden="true">
      <span class="year-ghost">1945</span>
      <span class="year-stroke"></span>
    </div>

    <div class="opening-copy">
      <div class="opening-kicker">
        <span>1945年8月15日</span>
        <i></i>
        <span>日本宣布无条件投降</span>
      </div>
      <h1 aria-label="日本宣布无条件投降">
        <span class="mask-line"><span>日本宣布</span></span>
        <span class="mask-line accent"><span>无条件投降</span></span>
      </h1>
      <p>十四年烽火，山河重光。中国人民抗日战争与世界反法西斯战争迎来胜利。</p>
    </div>

    <div class="date-sequence" aria-hidden="true">
      <div class="date-step step-one">
        <span>08.15</span>
        <strong>宣布接受《波茨坦公告》</strong>
      </div>
      <div class="date-link"></div>
      <div class="date-step step-two">
        <span>09.02</span>
        <strong>签署投降书</strong>
      </div>
      <div class="date-link"></div>
      <div class="date-step step-three">
        <span>09.09</span>
        <strong>南京中国战区受降</strong>
      </div>
    </div>

    <div class="victory-seal" aria-hidden="true">
      <span>胜</span>
      <span>利</span>
    </div>

    <div class="opening-hud bottom" aria-hidden="true">
      <span>档案影像 · 1945.09.09 南京受降仪式</span>
      <span>Blood & Memory · Peace Forever</span>
    </div>

    <button class="skip-button" type="button" @click="finish">
      跳过开场
      <span aria-hidden="true">↗</span>
    </button>

    <div class="opening-progress" aria-hidden="true"><i></i></div>
    <div class="wipe-left" aria-hidden="true"></div>
    <div class="wipe-right" aria-hidden="true"></div>
  </div>
</template>

<style scoped>
.opening {
  position: fixed;
  inset: 0;
  z-index: 1000;
  overflow: hidden;
  background: #140305;
  color: var(--lt);
  isolation: isolate;
}

.opening.leaving {
  pointer-events: none;
}

.opening-image,
.opening-veil,
.opening-grid {
  position: absolute;
  inset: 0;
}

.opening-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 72% 50%;
  filter: grayscale(1) sepia(0.48) saturate(2) hue-rotate(321deg) contrast(1.2) brightness(0.62);
  animation: openingImage 5.8s cubic-bezier(0.2, 0.8, 0.2, 1) both;
}

.opening-veil {
  z-index: 2;
  background:
    linear-gradient(90deg, rgba(13, 2, 4, 0.98) 0%, rgba(43, 4, 8, 0.92) 34%, rgba(44, 5, 10, 0.42) 62%, rgba(20, 2, 5, 0.16) 100%),
    linear-gradient(0deg, rgba(11, 1, 3, 0.88) 0%, transparent 48%),
    linear-gradient(180deg, rgba(11, 1, 3, 0.68) 0%, transparent 20%);
}

.opening-grid {
  z-index: 3;
  opacity: 0.28;
  background:
    linear-gradient(90deg, rgba(255, 226, 219, 0.11) 1px, transparent 1px) 0 0 / 8.333vw 100%,
    linear-gradient(rgba(255, 226, 219, 0.06) 1px, transparent 1px) 0 0 / 100% 10vh;
  mask-image: linear-gradient(90deg, black, transparent 78%);
}

.scan-line {
  position: absolute;
  top: 0;
  bottom: 0;
  left: -4vw;
  z-index: 4;
  width: 1px;
  background: rgba(255, 104, 99, 0.72);
  box-shadow: 0 0 30px rgba(255, 92, 87, 0.58);
  animation: scanLine 2.8s cubic-bezier(0.55, 0, 0.45, 1) 0.15s both;
}

.opening-hud {
  position: absolute;
  left: 5.5vw;
  right: 5.5vw;
  z-index: 8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  color: rgba(246, 237, 231, 0.64);
  font-family: var(--util);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.2em;
  text-transform: uppercase;
}

.opening-hud.top {
  top: 32px;
  padding-bottom: 17px;
  border-bottom: 1px solid rgba(246, 237, 231, 0.13);
  animation: hudIn 0.7s ease 0.25s both;
}

.opening-hud.top i {
  display: inline-block;
  width: 7px;
  height: 7px;
  margin-right: 10px;
  border-radius: 50%;
  background: #f25d58;
  box-shadow: 0 0 0 4px rgba(242, 93, 88, 0.2);
  animation: pulse 1.3s ease-in-out infinite;
}

.opening-hud.bottom {
  bottom: 28px;
  padding-top: 16px;
  border-top: 1px solid rgba(246, 237, 231, 0.13);
  animation: hudIn 0.7s ease 0.65s both;
}

.opening-year {
  position: absolute;
  right: 5.5vw;
  top: 10.5vh;
  z-index: 4;
  font-family: var(--util);
  line-height: 0.78;
  text-align: right;
  pointer-events: none;
}

.year-ghost {
  display: block;
  color: rgba(255, 231, 225, 0.055);
  font-size: clamp(130px, 25vw, 410px);
  font-weight: 800;
  letter-spacing: -0.08em;
  animation: yearGhost 5.4s ease-out both;
}

.year-stroke {
  display: block;
  width: 140px;
  height: 3px;
  margin: 22px 0 0 auto;
  background: linear-gradient(90deg, transparent, #ec5853);
  transform-origin: right;
  animation: strokeGrow 1s var(--ease) 0.55s both;
}

.opening-copy {
  position: absolute;
  left: 6vw;
  bottom: 21vh;
  z-index: 7;
  width: min(72vw, 1100px);
}

.opening-kicker {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: clamp(18px, 3vh, 32px);
  color: rgba(246, 237, 231, 0.8);
  font-family: var(--util);
  font-size: clamp(10px, 0.95vw, 13px);
  font-weight: 700;
  letter-spacing: 0.19em;
  text-transform: uppercase;
  animation: metaIn 0.8s var(--ease) 0.65s both;
}

.opening-kicker i {
  width: 38px;
  height: 1px;
  background: #ed5b57;
}

.opening-copy h1 {
  font-family: var(--display);
  font-size: clamp(62px, 9.5vw, 176px);
  font-weight: 850;
  line-height: 0.98;
  letter-spacing: -0.058em;
  text-shadow: 0 22px 80px rgba(0, 0, 0, 0.43);
}

.mask-line {
  display: block;
  overflow: hidden;
  padding-bottom: 0.08em;
  margin-bottom: -0.08em;
}

.mask-line > span {
  display: block;
  transform: translateY(118%);
  animation: maskReveal 1.05s var(--ease) both;
}

.mask-line:nth-child(1) > span {
  animation-delay: 0.9s;
}

.mask-line:nth-child(2) > span {
  animation-delay: 1.08s;
}

.mask-line.accent > span {
  color: #ff6964;
}

.opening-copy p {
  max-width: 640px;
  margin-top: clamp(20px, 3.3vh, 36px);
  color: rgba(246, 237, 231, 0.82);
  font-size: clamp(13px, 1.35vw, 19px);
  line-height: 1.78;
  animation: metaIn 0.9s var(--ease) 1.55s both;
}

.date-sequence {
  position: absolute;
  right: 5.5vw;
  bottom: 21vh;
  z-index: 8;
  display: flex;
  align-items: center;
  gap: 12px;
  animation: metaIn 0.8s var(--ease) 1.35s both;
}

.date-step {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 92px;
}

.date-step span {
  color: #ff746f;
  font-family: var(--util);
  font-size: 21px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.date-step strong {
  color: rgba(246, 237, 231, 0.68);
  font-size: 10px;
  font-weight: 500;
  line-height: 1.45;
}

.date-link {
  width: 30px;
  height: 1px;
  background: rgba(246, 237, 231, 0.24);
}

.date-step.step-two {
  animation: stepGlow 4.4s ease 1.9s both;
}

.date-step.step-three {
  animation: stepGlow 4.4s ease 2.45s both;
}

.victory-seal {
  position: absolute;
  top: 26vh;
  right: 7vw;
  z-index: 8;
  display: grid;
  grid-template-columns: 1fr;
  gap: 0;
  width: 52px;
  padding: 9px 7px;
  border: 1px solid rgba(255, 111, 106, 0.65);
  color: #ff7a75;
  font-family: var(--display);
  font-size: 21px;
  font-weight: 800;
  line-height: 1.25;
  text-align: center;
  animation: sealIn 0.8s var(--ease) 2.2s both;
  transform: rotate(4deg);
}

.skip-button {
  position: absolute;
  right: 5.5vw;
  bottom: 68px;
  z-index: 12;
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 9px 14px;
  border: 1px solid rgba(246, 237, 231, 0.36);
  border-radius: 999px;
  background: rgba(22, 4, 7, 0.38);
  color: rgba(246, 237, 231, 0.84);
  font-size: 11px;
  backdrop-filter: blur(9px);
  animation: metaIn 0.7s ease 0.9s both;
  transition: background 0.25s, color 0.25s;
}

.skip-button:hover {
  background: var(--lt);
  color: var(--ink);
}

.opening-progress {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 15;
  height: 3px;
  background: rgba(255, 238, 232, 0.12);
}

.opening-progress i {
  display: block;
  width: 100%;
  height: 100%;
  transform: scaleX(0);
  transform-origin: 0 50%;
  background: linear-gradient(90deg, #921219, #ff6a65);
  animation: progress 5.35s linear both;
}

.wipe-left,
.wipe-right {
  position: absolute;
  top: 0;
  bottom: 0;
  z-index: 20;
  width: 51%;
  background:
    linear-gradient(90deg, rgba(84, 8, 13, 0.94), #200407 68%, #100305),
    #170406;
  transform: scaleY(0);
  transform-origin: 50% 100%;
  pointer-events: none;
}

.wipe-left {
  left: 0;
  animation: wipeFromBottom 0.84s cubic-bezier(0.76, 0, 0.24, 1) 4.16s forwards;
}

.wipe-right {
  right: 0;
  animation: wipeFromBottom 0.84s cubic-bezier(0.76, 0, 0.24, 1) 4.28s forwards;
}

.opening.leaving .wipe-left,
.opening.leaving .wipe-right {
  animation: wipeFromBottom 0.62s cubic-bezier(0.76, 0, 0.24, 1) forwards !important;
}

.opening.leaving .wipe-right {
  animation-delay: 0.06s !important;
}

@keyframes openingImage {
  0% { opacity: 0; transform: scale(1.2); }
  14% { opacity: 1; }
  100% { opacity: 1; transform: scale(1.055); }
}

@keyframes scanLine {
  0% { left: -4vw; opacity: 0; }
  10% { opacity: 1; }
  85% { opacity: 0.65; }
  100% { left: 103vw; opacity: 0; }
}

@keyframes yearGhost {
  0% { opacity: 0; transform: translateY(24px); }
  25% { opacity: 1; transform: none; }
  100% { opacity: 0.8; transform: translateY(-8px); }
}

@keyframes maskReveal {
  from { transform: translateY(118%); }
  to { transform: none; }
}

@keyframes metaIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: none; }
}

@keyframes hudIn {
  from { opacity: 0; transform: translateY(-8px); }
  to { opacity: 1; transform: none; }
}

@keyframes strokeGrow {
  from { transform: scaleX(0); }
  to { transform: scaleX(1); }
}

@keyframes sealIn {
  from { opacity: 0; transform: rotate(4deg) scale(1.4); }
  to { opacity: 1; transform: rotate(4deg) scale(1); }
}

@keyframes stepGlow {
  0%, 15%, 100% { color: inherit; transform: none; }
  20%, 34% { transform: translateY(-5px); }
}

@keyframes progress {
  to { transform: scaleX(1); }
}

@keyframes wipeFromBottom {
  from { transform: scaleY(0); }
  to { transform: scaleY(1); }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.38; }
}

@media (max-width: 900px) {
  .opening-image img {
    object-position: 76% 50%;
  }

  .opening-hud {
    left: 6vw;
    right: 6vw;
    font-size: 8.5px;
    letter-spacing: 0.14em;
  }

  .opening-hud.top span:last-child,
  .opening-hud.bottom span:last-child {
    display: none;
  }

  .opening-year {
    top: 15vh;
    right: 5vw;
  }

  .year-ghost {
    font-size: 42vw;
  }

  .opening-copy {
    left: 6vw;
    right: 6vw;
    bottom: 17vh;
    width: auto;
  }

  .opening-copy h1 {
    font-size: clamp(44px, 13vw, 74px);
  }

  .opening-copy p {
    max-width: 86vw;
    font-size: 13px;
  }

  .date-sequence {
    display: none;
  }

  .victory-seal {
    top: 22vh;
    right: 6vw;
    width: 42px;
    font-size: 17px;
  }

  .skip-button {
    right: 5vw;
    bottom: 54px;
    min-height: 42px;
    padding: 10px 14px;
  }
}

@media (max-width: 480px) {
  .opening-copy {
    bottom: 15vh;
  }

  .opening-copy h1 {
    font-size: 43px;
  }

  .opening-copy p {
    font-size: 12.5px;
    line-height: 1.65;
  }

  .opening-kicker {
    font-size: 8.5px;
    letter-spacing: 0.12em;
  }
}

@media (prefers-reduced-motion: reduce) {
  .opening-image img,
  .opening-copy *,
  .opening-hud,
  .year-ghost,
  .year-stroke,
  .date-sequence,
  .victory-seal,
  .skip-button {
    animation: none !important;
    opacity: 1 !important;
    transform: none !important;
  }

  .mask-line > span {
    transform: none !important;
  }

  .scan-line,
  .wipe-left,
  .wipe-right {
    display: none;
  }
}
</style>
