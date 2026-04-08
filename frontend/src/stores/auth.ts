import { defineStore } from 'pinia'
import { ref } from 'vue'

const TOKEN_KEY = 'where_satoken'
const USER_KEY = 'where_username'

function readStoredToken() {
  return localStorage.getItem(TOKEN_KEY)
}

function readStoredUsername() {
  return localStorage.getItem(USER_KEY)
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(readStoredToken())
  const username = ref<string | null>(readStoredUsername())

  function setSession(t: string | null, u: string | null) {
    token.value = t
    username.value = u
    if (t) localStorage.setItem(TOKEN_KEY, t)
    else localStorage.removeItem(TOKEN_KEY)
    if (u) localStorage.setItem(USER_KEY, u)
    else localStorage.removeItem(USER_KEY)
  }

  function logout() {
    setSession(null, null)
  }

  return { token, username, setSession, logout }
})
