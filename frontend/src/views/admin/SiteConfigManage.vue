<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import {
  NButton,
  NCard,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NSpace,
  NSpin,
  NUpload,
  useMessage,
} from 'naive-ui'
import type { UploadCustomRequestOptions } from 'naive-ui'
import type { AxiosError } from 'axios'
import {
  fetchCompanyIconBlobUrl,
  getAiConfigApi,
  getSystemNameApi,
  loginBgImageUrl,
  loginIconImageUrl,
  updateAiConfigApi,
  updateSystemNameApi,
  uploadCompanyIconApi,
  uploadLoginBgApi,
  uploadLoginIconApi,
} from '@/api/siteConfig'
import { COVER_UPLOAD_ACCEPT, isAllowedCoverUploadFile } from '@/utils/coverUpload'
import {
  CheckmarkOutline,
  CloudUploadOutline,
} from '@vicons/ionicons5'

const message = useMessage()

const loading = ref(true)
const savingName = ref(false)
const savingAi = ref(false)

const formSystemName = ref('')
const formAiApiKey = ref('')
const formAiModel = ref('')
const aiKeyMasked = ref('')

/** 刷新公开图预览（上传后 bump） */
const publicBust = ref(0)

const loginBgOk = ref(false)
const loginIconOk = ref(false)
const companyIconBlobUrl = ref<string | null>(null)

let companyRevoke: string | null = null

function revokeCompany() {
  if (companyRevoke) {
    URL.revokeObjectURL(companyRevoke)
    companyRevoke = null
  }
}

async function refreshCompanyPreview() {
  revokeCompany()
  companyIconBlobUrl.value = null
  const u = await fetchCompanyIconBlobUrl(publicBust.value || undefined)
  if (u) {
    companyRevoke = u
    companyIconBlobUrl.value = u
  }
}

async function load() {
  loading.value = true
  try {
    formSystemName.value = await getSystemNameApi()
    publicBust.value = Date.now()
    loginBgOk.value = false
    loginIconOk.value = false
    await refreshCompanyPreview()
    try {
      const ai = await getAiConfigApi()
      aiKeyMasked.value = ai.apiKey || ''
      formAiApiKey.value = ''
      formAiModel.value = ai.model || ''
    } catch {
      /* 忽略 AI 配置加载失败 */
    }
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    loading.value = false
  }
}

function extractErr(e: unknown) {
  const ax = e as AxiosError<{ message?: string }>
  const d = ax.response?.data
  if (d && typeof d === 'object' && 'message' in d && typeof d.message === 'string') {
    return d.message
  }
  if (typeof ax.response?.data === 'string') return ax.response.data
  return '操作失败'
}

async function saveSystemName() {
  savingName.value = true
  try {
    await updateSystemNameApi(formSystemName.value.trim() || null)
    message.success('系统名称已保存')
    await load()
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    savingName.value = false
  }
}

async function saveAiConfig() {
  savingAi.value = true
  try {
    const newKey = formAiApiKey.value.trim()
    const result = await updateAiConfigApi(
      newKey || null,
      formAiModel.value.trim(),
    )
    aiKeyMasked.value = result.apiKey || ''
    formAiApiKey.value = ''
    formAiModel.value = result.model || ''
    message.success('AI 配置已保存')
  } catch (e) {
    message.error(extractErr(e))
  } finally {
    savingAi.value = false
  }
}

function customUpload(
  kind: 'loginBg' | 'loginIcon' | 'companyIcon',
  options: UploadCustomRequestOptions,
) {
  const { file } = options
  const raw = file.file as File | null
  if (!raw) {
    options.onError?.()
    return
  }
  if (!isAllowedCoverUploadFile(raw)) {
    message.warning('仅支持 PNG、JPG、JPEG')
    options.onError?.()
    return
  }
  ;(async () => {
    try {
      if (kind === 'loginBg') await uploadLoginBgApi(raw)
      else if (kind === 'loginIcon') await uploadLoginIconApi(raw)
      else await uploadCompanyIconApi(raw)
      message.success('已上传')
      publicBust.value = Date.now()
      if (kind === 'companyIcon') await refreshCompanyPreview()
      options.onFinish?.()
    } catch (e) {
      message.error(extractErr(e))
      options.onError?.()
    }
  })()
}

function onLoginBgLoad() {
  loginBgOk.value = true
}
function onLoginBgError() {
  loginBgOk.value = false
}
function onLoginIconLoad() {
  loginIconOk.value = true
}
function onLoginIconError() {
  loginIconOk.value = false
}

onMounted(() => {
  load()
})

onUnmounted(() => {
  revokeCompany()
})
</script>

<template>
  <div class="admin-page">
    <div class="admin-page__head">
      <h1 class="admin-page__title">系统配置</h1>
    </div>

    <NSpin :show="loading">
      <NSpace vertical size="large" style="width: 100%">
        <NCard title="登录页背景图" size="small" :bordered="true" class="admin-page__card">
          <div class="site-row">
            <div class="site-preview site-preview--wide">
              <img
                v-show="loginBgOk"
                :key="'bg-' + publicBust"
                class="site-preview__img"
                :src="loginBgImageUrl(publicBust || undefined)"
                alt=""
                @load="onLoginBgLoad"
                @error="onLoginBgError"
              />
              <span v-if="!loginBgOk" class="site-preview__placeholder">未配置或加载失败（登录页将使用默认渐变）</span>
            </div>
            <NUpload
              :show-file-list="false"
              :accept="COVER_UPLOAD_ACCEPT"
              :custom-request="(o) => customUpload('loginBg', o)"
            >
              <NButton>
                <template #icon>
                  <NIcon><CloudUploadOutline /></NIcon>
                </template>
                上传背景图
              </NButton>
            </NUpload>
          </div>
        </NCard>

        <NCard title="登录页 icon" size="small" :bordered="true" class="admin-page__card">
          <div class="site-row">
            <div class="site-preview">
              <img
                v-show="loginIconOk"
                :key="'li-' + publicBust"
                class="site-preview__img site-preview__img--icon"
                :src="loginIconImageUrl(publicBust || undefined)"
                alt=""
                @load="onLoginIconLoad"
                @error="onLoginIconError"
              />
              <span v-if="!loginIconOk" class="site-preview__placeholder">未配置（将使用默认图标）</span>
            </div>
            <NUpload
              :show-file-list="false"
              :accept="COVER_UPLOAD_ACCEPT"
              :custom-request="(o) => customUpload('loginIcon', o)"
            >
              <NButton>
                <template #icon>
                  <NIcon><CloudUploadOutline /></NIcon>
                </template>
                上传 icon
              </NButton>
            </NUpload>
          </div>
        </NCard>

        <NCard title="公司 icon（顶栏）" size="small" :bordered="true" class="admin-page__card">
          <div class="site-row">
            <div class="site-preview">
              <img
                v-if="companyIconBlobUrl"
                :src="companyIconBlobUrl"
                class="site-preview__img site-preview__img--icon"
                alt=""
              />
              <span v-else class="site-preview__placeholder">未配置（将使用默认图标）</span>
            </div>
            <NUpload
              :show-file-list="false"
              :accept="COVER_UPLOAD_ACCEPT"
              :custom-request="(o) => customUpload('companyIcon', o)"
            >
              <NButton>
                <template #icon>
                  <NIcon><CloudUploadOutline /></NIcon>
                </template>
                上传公司 icon
              </NButton>
            </NUpload>
          </div>
        </NCard>

        <NCard title="系统名称（顶栏）" size="small" :bordered="true" class="admin-page__card">
          <NForm label-placement="left" label-width="88">
            <NFormItem label="系统名称">
              <NSpace>
                <NInput
                  v-model:value="formSystemName"
                  placeholder="留空则使用默认标题"
                  maxlength="255"
                  show-count
                  style="min-width: min(360px, 88vw)"
                />
                <NButton type="primary" :loading="savingName" @click="saveSystemName">
                  <template #icon>
                    <NIcon><CheckmarkOutline /></NIcon>
                  </template>
                  保存
                </NButton>
              </NSpace>
            </NFormItem>
          </NForm>
        </NCard>

        <NCard title="AI 助手配置" size="small" :bordered="true" class="admin-page__card">
          <NForm label-placement="left" label-width="88">
            <NFormItem label="API Key">
              <NSpace vertical style="width: 100%">
                <span v-if="aiKeyMasked" class="ai-key-masked">当前 Key：{{ aiKeyMasked }}</span>
                <NSpace>
                  <NInput
                    v-model:value="formAiApiKey"
                    type="password"
                    show-password-on="click"
                    placeholder="输入新 Key 以更新（留空保持不变）"
                    maxlength="512"
                    style="min-width: min(360px, 88vw)"
                  />
                </NSpace>
              </NSpace>
            </NFormItem>
            <NFormItem label="模型名称">
              <NSpace>
                <NInput
                  v-model:value="formAiModel"
                  placeholder="deepseek-ai/DeepSeek-V3"
                  maxlength="255"
                  style="min-width: min(360px, 88vw)"
                />
                <NButton type="primary" :loading="savingAi" @click="saveAiConfig">
                  <template #icon>
                    <NIcon><CheckmarkOutline /></NIcon>
                  </template>
                  保存
                </NButton>
              </NSpace>
            </NFormItem>
          </NForm>
        </NCard>
      </NSpace>
    </NSpin>
  </div>
</template>

<style scoped>
.site-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  gap: 16px;
}

.site-preview {
  min-width: 120px;
  min-height: 80px;
  border-radius: var(--app-radius);
  border: 1px dashed #e5e6eb;
  background: #fafafa;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
  box-sizing: border-box;
}

.site-preview--wide {
  width: 100%;
  max-width: 420px;
  min-height: 140px;
}

.site-preview__img {
  max-width: 100%;
  max-height: 160px;
  object-fit: contain;
  display: block;
}

.site-preview__img--icon {
  width: 48px;
  height: 48px;
  object-fit: contain;
}

.site-preview__placeholder {
  font-size: 13px;
  color: #94a3b8;
  text-align: center;
  padding: 8px;
}

.ai-key-masked {
  font-size: 13px;
  color: #64748b;
  font-family: 'Cascadia Code', 'Fira Code', Consolas, monospace;
}
</style>
