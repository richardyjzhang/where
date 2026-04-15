<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NIcon,
  useMessage,
} from 'naive-ui'
import {
  PersonOutline,
  LockClosedOutline,
  ChevronForwardOutline,
  CheckmarkOutline,
} from '@vicons/ionicons5'
import { loginPasswordHash } from '@/utils/passwordHash'
import { loginApi } from '@/api/auth'
import { loginBgImageUrl, loginIconImageUrl } from '@/api/siteConfig'
import { useAuthStore } from '@/stores/auth'
import { THEME_PRIMARY } from '@/theme'
import type { AxiosError } from 'axios'

const router = useRouter()
const route = useRoute()
const message = useMessage()
const auth = useAuthStore()

const baseUrl = import.meta.env.BASE_URL
const brochureIconUrl = `${baseUrl}catalog-brochure.svg`

/** 服务端有配置且可加载时用登录页背景图，否则沿用默认 bg.png */
const useCustomLoginBg = ref(false)
const loginIconSrc = ref(brochureIconUrl)

const bgStyle = computed(() => {
  if (useCustomLoginBg.value) {
    return `url('${loginBgImageUrl()}')`
  }
  const gradient = `linear-gradient(135deg, #070d14 0%, ${THEME_PRIMARY} 48%, #050a10 100%)`
  return `${gradient}, url('${baseUrl}bg.png')`
})

onMounted(() => {
  const probeBg = new Image()
  probeBg.onload = () => {
    useCustomLoginBg.value = true
  }
  probeBg.onerror = () => {
    useCustomLoginBg.value = false
  }
  probeBg.src = loginBgImageUrl()

  const probeIcon = new Image()
  probeIcon.onload = () => {
    loginIconSrc.value = loginIconImageUrl()
  }
  probeIcon.onerror = () => {
    loginIconSrc.value = brochureIconUrl
  }
  probeIcon.src = loginIconImageUrl()
})

const username = ref('')
const password = ref('')
const loading = ref(false)

const sliderFillPending = 'rgba(28, 77, 141, 0.22)'

// ── 滑块验证（与 sutong-ai-bridge LoginPage 一致）────────────────
const HANDLE_W = 44
const trackRef = ref<HTMLElement | null>(null)
const handleLeft = ref(0)
const sliderVerified = ref(false)
let dragging = false
let startX = 0

function sliderStart(e: MouseEvent | TouchEvent) {
  if (sliderVerified.value) return
  dragging = true
  startX = 'touches' in e ? (e.touches[0]?.clientX ?? 0) : e.clientX
  window.addEventListener('mousemove', sliderMove)
  window.addEventListener('mouseup', sliderEnd)
  window.addEventListener('touchmove', sliderMove, { passive: false })
  window.addEventListener('touchend', sliderEnd)
}

function sliderMove(e: MouseEvent | TouchEvent) {
  if (!dragging || !trackRef.value) return
  if ('cancelable' in e && e.cancelable) e.preventDefault()
  const clientX = 'touches' in e ? (e.touches[0]?.clientX ?? startX) : e.clientX
  const trackW = trackRef.value.clientWidth
  const maxLeft = trackW - HANDLE_W
  const delta = clientX - startX
  handleLeft.value = Math.min(Math.max(0, delta), maxLeft)
  if (handleLeft.value >= maxLeft - 2) {
    handleLeft.value = maxLeft
    sliderVerified.value = true
    sliderEnd()
  }
}

function sliderEnd() {
  if (!sliderVerified.value) handleLeft.value = 0
  dragging = false
  window.removeEventListener('mousemove', sliderMove)
  window.removeEventListener('mouseup', sliderEnd)
  window.removeEventListener('touchmove', sliderMove)
  window.removeEventListener('touchend', sliderEnd)
}
// ───────────────────────────────────────────────────────────────

function resetSlider() {
  sliderVerified.value = false
  handleLeft.value = 0
}

async function handleLogin() {
  const u = username.value.trim()
  if (!u) {
    message.warning('请输入用户名')
    return
  }
  if (!password.value) {
    message.warning('请输入密码')
    return
  }
  if (!sliderVerified.value) {
    message.warning('请先完成滑块验证')
    return
  }

  loading.value = true
  try {
    const passwordHash = loginPasswordHash(u, password.value)
    const res = await loginApi(u, passwordHash)
    auth.setSession(res.token, res.username, res.nickname, res.admin)

    const redir = route.query.redirect
    if (typeof redir === 'string' && redir.startsWith('/') && !redir.startsWith('//')) {
      await router.replace(redir)
    } else if (res.admin) {
      await router.replace({ name: 'admin-categories' })
    } else {
      await router.replace({ name: 'catalog' })
    }
  } catch (e) {
    const ax = e as AxiosError<{ message?: string }>
    const msg =
      ax.response?.data?.message ??
      (typeof ax.response?.data === 'string' ? ax.response.data : null) ??
      '登录失败'
    message.error(msg)
    resetSlider()
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div
      class="login-bg"
      :style="{
        backgroundImage: bgStyle,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
        backgroundRepeat: 'no-repeat',
        backgroundColor: THEME_PRIMARY,
      }"
    />
    <div class="login-overlay" />

    <div class="login-card-wrap">
      <div class="login-card">
        <div class="login-title-row">
          <img
            class="login-brochure-icon"
            :src="loginIconSrc"
            alt=""
          />
          <h1 class="login-h1">企业产品及案例展示系统</h1>
        </div>

        <div class="login-divider" />

        <NForm label-placement="left" :show-label="false" class="login-form">
          <NFormItem>
            <NInput
              v-model:value="username"
              size="large"
              placeholder="用户名"
              :input-props="{ autocomplete: 'username' }"
              style="--n-border-radius: 12px"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <NIcon :size="18" :color="THEME_PRIMARY">
                  <PersonOutline />
                </NIcon>
              </template>
            </NInput>
          </NFormItem>
          <NFormItem>
            <NInput
              v-model:value="password"
              type="password"
              size="large"
              placeholder="密码"
              show-password-on="mousedown"
              :input-props="{ autocomplete: 'current-password' }"
              style="--n-border-radius: 12px"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <NIcon :size="18" :color="THEME_PRIMARY">
                  <LockClosedOutline />
                </NIcon>
              </template>
            </NInput>
          </NFormItem>

          <NFormItem>
            <div
              ref="trackRef"
              class="login-slider-track"
            >
              <div
                class="login-slider-fill"
                :style="{
                  width: handleLeft + HANDLE_W / 2 + 'px',
                  background: sliderVerified ? '#22c55e' : sliderFillPending,
                  borderRadius: '12px 0 0 12px',
                }"
              />
              <span
                class="login-slider-hint"
                :style="{ opacity: handleLeft > 30 ? 0 : 1 }"
              >向右滑动完成验证</span>
              <span
                v-if="sliderVerified"
                class="login-slider-ok"
              >验证成功</span>

              <div
                class="login-slider-handle"
                :style="{
                  width: HANDLE_W + 'px',
                  left: handleLeft + 'px',
                  background: sliderVerified ? '#22c55e' : THEME_PRIMARY,
                  cursor: sliderVerified ? 'default' : 'grab',
                }"
                @mousedown="sliderStart"
                @touchstart.prevent="sliderStart"
              >
                <NIcon :size="18" color="#fff">
                  <CheckmarkOutline v-if="sliderVerified" />
                  <ChevronForwardOutline v-else />
                </NIcon>
              </div>
            </div>
          </NFormItem>

          <NButton
            type="primary"
            size="large"
            block
            :loading="loading"
            :disabled="!sliderVerified"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </NButton>
        </NForm>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  position: fixed;
  inset: 0;
  z-index: 100;
  overflow: auto;
  text-align: left;
}

.login-bg {
  position: absolute;
  inset: 0;
}

.login-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: rgba(0, 0, 0, 0.25);
}

.login-card-wrap {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 25rem;
  margin: 0 auto;
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  box-sizing: border-box;
}

.login-card {
  width: 100%;
  border-radius: 1.125rem;
  padding: 2rem;
  background: #fff;
  border: none;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.18);
  box-sizing: border-box;
}

.login-title-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1.75rem;
}

.login-brochure-icon {
  display: block;
  max-width: 80%;
  max-height: 64px;
  object-fit: contain;
}

.login-h1 {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 700;
  letter-spacing: 0.02em;
  line-height: 1.35;
  color: var(--theme-primary);
  font-family: var(--sans, system-ui, sans-serif);
  text-align: center;
}

.login-sub {
  margin: 0.25rem 0 0;
  font-size: 0.75rem;
  color: #64748b;
}

.login-divider {
  margin-bottom: 1.5rem;
  border-top: 1px solid rgba(0, 0, 0, 0.08);
}

.login-form {
  text-align: left;
}

.login-slider-track {
  position: relative;
  width: 100%;
  height: 42px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #f1f5f9;
  overflow: hidden;
  user-select: none;
  cursor: default;
}

.login-slider-fill {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  transition: background-color 0.2s;
}

.login-slider-hint {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  color: #94a3b8;
  pointer-events: none;
  transition: opacity 0.2s;
}

.login-slider-ok {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  font-weight: 500;
  color: #15803d;
  pointer-events: none;
}

.login-slider-handle {
  position: absolute;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 11px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  transition: background-color 0.2s;
}

@media (prefers-color-scheme: dark) {
  .login-slider-track {
    border-color: #2e303a;
    background: rgba(15, 23, 42, 0.5);
  }
}

.login-btn {
  border-radius: 12px;
  height: 44px;
  font-size: 15px;
  letter-spacing: 2px;
  margin-top: 0.25rem;
}

@media (prefers-color-scheme: dark) {
  .login-card {
    background: #1e2028;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  }

  .login-h1 {
    color: #e2e8f0;
  }

  .login-sub {
    color: #94a3b8;
  }
}
</style>
