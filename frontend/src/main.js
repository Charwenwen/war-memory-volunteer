import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import './styles.css'

const revealObserver = 'IntersectionObserver' in window
  ? new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible')
          revealObserver.unobserve(entry.target)
        }
      })
    }, { threshold: 0.12, rootMargin: '0px 0px -6% 0px' })
  : null

const app = createApp(App)
app.use(router)
app.directive('reveal', {
  mounted(el, binding) {
    el.classList.add('reveal-item')
    if (binding.value) el.style.setProperty('--reveal-delay', `${binding.value}ms`)
    if (!revealObserver || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      el.classList.add('is-visible')
    } else {
      revealObserver.observe(el)
    }
  },
  unmounted(el) {
    if (revealObserver) revealObserver.unobserve(el)
  }
})
app.mount('#app')
