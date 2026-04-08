import { defineStore } from 'pinia'
import { ref } from 'vue'

const TOKEN_KEY = 'where_satoken'
const USER_KEY = 'where_username'
const NICKNAME_KEY = 'where_nickname'

function readStoredToken() {
  return localStorage.getItem(TOKEN_KEY)
}

function readStoredUsername() {
  return localStorage.getItem(USER_KEY)
}

function readStoredNickname() {
  return localStorage.getItem(NICKNAME_KEY)
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(readStoredToken())
  const username = ref<string | null>(readStoredUsername())
  const nickname = ref<string | null>(readStoredNickname())

  function setSession(
    t: string | null,
    u: string | null,
    nick?: string | null,
  ) {
    token.value = t
    username.value = u
    const n =
      nick != null && String(nick).trim() !== '' ? String(nick).trim() : null
    nickname.value = n
    if (t) localStorage.setItem(TOKEN_KEY, t)
    else localStorage.removeItem(TOKEN_KEY)
    if (u) localStorage.setItem(USER_KEY, u)
    else localStorage.removeItem(USER_KEY)
    if (n) localStorage.setItem(NICKNAME_KEY, n)
    else localStorage.removeItem(NICKNAME_KEY)
  }

  function logout() {
    setSession(null, null)
  }

  return { token, username, nickname, setSession, logout }
})
