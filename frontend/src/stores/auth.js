import { computed, reactive } from 'vue'
import { api, clearSession, getStoredUser, getToken, setSession } from '../lib/api'

const state = reactive({
  token: getToken(),
  user: getStoredUser(),
  loading: false
})

export function useAuth() {
  const isAuthenticated = computed(() => Boolean(state.token && state.user))
  const role = computed(() => state.user?.role || '')

  async function login(username, password) {
    const data = await api('/api/auth/login', {
      method: 'POST',
      body: { username, password }
    })
    state.token = data.token
    state.user = data.user
    setSession(data.token, data.user)
    return data.user
  }

  async function register(payload) {
    const data = await api('/api/auth/register', {
      method: 'POST',
      body: payload
    })
    state.token = data.token
    state.user = data.user
    setSession(data.token, data.user)
    return data.user
  }

  async function refresh() {
    if (!state.token) return null
    try {
      const user = await api('/api/auth/me')
      state.user = user
      localStorage.setItem('memory_site_user', JSON.stringify(user))
      return user
    } catch (error) {
      if (error.status === 401) logout(false)
      return null
    }
  }

  async function logout(callServer = true) {
    if (callServer && state.token) {
      await api('/api/auth/logout', { method: 'POST' }).catch(() => {})
    }
    state.token = ''
    state.user = null
    clearSession()
  }

  return {
    state,
    isAuthenticated,
    role,
    login,
    register,
    refresh,
    logout
  }
}
