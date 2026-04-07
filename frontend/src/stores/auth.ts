import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(null)
  const username = ref<string | null>(null)

  function setSession(t: string | null, u: string | null) {
    token.value = t
    username.value = u
  }

  function logout() {
    token.value = null
    username.value = null
  }

  return { token, username, setSession, logout }
})
