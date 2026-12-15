<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import SiteHeader from './components/SiteHeader.vue'
import SiteFooter from './components/SiteFooter.vue'
import OpeningAnimation from './components/OpeningAnimation.vue'

const OPENING_KEY = 'memory_site_opening_seen_v2'
const route = useRoute()
const showOpening = ref(false)
const manualReplay = ref(false)

onMounted(() => {
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  const seen = localStorage.getItem(OPENING_KEY) === '1'
  if (!seen && !reduce) {
    manualReplay.value = false
    showOpening.value = true
    document.documentElement.classList.add('opening-lock')
  } else if (!seen) {
    localStorage.setItem(OPENING_KEY, '1')
  }
})

function replayOpening() {
  manualReplay.value = true
  showOpening.value = true
  document.documentElement.classList.add('opening-lock')
  window.scrollTo({ top: 0, behavior: 'auto' })
}

function finishOpening() {
  showOpening.value = false
  manualReplay.value = false
  document.documentElement.classList.remove('opening-lock')
  localStorage.setItem(OPENING_KEY, '1')
}
</script>

<template>
  <OpeningAnimation
    v-if="showOpening"
    :manual="manualReplay"
    @finish="finishOpening"
  />
  <div class="app-shell" :class="{ 'app-blurred': showOpening }">
    <SiteHeader @replay-opening="replayOpening" />
    <main :key="route.path">
      <RouterView />
    </main>
    <SiteFooter @replay-opening="replayOpening" />
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  transition: filter 0.8s var(--ease), transform 0.8s var(--ease);
}
.app-blurred {
  filter: blur(7px) brightness(0.55);
  transform: scale(1.015);
  pointer-events: none;
}
</style>
