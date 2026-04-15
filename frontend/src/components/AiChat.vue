<script setup lang="ts">
import { computed, nextTick, onUnmounted, ref, watch } from 'vue'
import { NButton, NIcon, NInput, NSpin } from 'naive-ui'
import {
  ChatbubbleEllipsesOutline,
  CloseOutline,
  SendOutline,
  TrashOutline,
} from '@vicons/ionicons5'
import MarkdownIt from 'markdown-it'
import { streamChat, type ChatMessage } from '@/api/chat'
import { useAuthStore } from '@/stores/auth'
import { THEME_PRIMARY } from '@/theme'

const md = new MarkdownIt({ html: false, linkify: true, breaks: true })
const auth = useAuthStore()

const open = ref(false)
const input = ref('')
const loading = ref(false)
const messages = ref<ChatMessage[]>([])
const streamingContent = ref('')
const listEl = ref<HTMLDivElement | null>(null)

let abortCtrl: AbortController | null = null

const isLoggedIn = computed(() => !!auth.token)

const displayMessages = computed(() => {
  const all = [...messages.value]
  if (streamingContent.value) {
    all.push({ role: 'assistant', content: streamingContent.value })
  }
  return all
})

function renderMd(text: string): string {
  return md.render(text)
}

function scrollToBottom() {
  nextTick(() => {
    if (listEl.value) {
      listEl.value.scrollTop = listEl.value.scrollHeight
    }
  })
}

watch(streamingContent, scrollToBottom)

function send() {
  const text = input.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  loading.value = true
  streamingContent.value = ''
  scrollToBottom()

  const history: ChatMessage[] = messages.value.map((m) => ({
    role: m.role,
    content: m.content,
  }))

  abortCtrl = streamChat(
    history,
    (chunk) => {
      streamingContent.value += chunk
    },
    () => {
      messages.value.push({ role: 'assistant', content: streamingContent.value })
      streamingContent.value = ''
      loading.value = false
    },
    (err) => {
      const errMsg = err || '请求失败'
      if (streamingContent.value) {
        messages.value.push({ role: 'assistant', content: streamingContent.value })
        streamingContent.value = ''
      }
      messages.value.push({ role: 'assistant', content: `⚠️ ${errMsg}` })
      loading.value = false
      scrollToBottom()
    },
  )
}

function clearHistory() {
  if (loading.value && abortCtrl) {
    abortCtrl.abort()
    abortCtrl = null
  }
  messages.value = []
  streamingContent.value = ''
  loading.value = false
}

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    send()
  }
}

onUnmounted(() => {
  if (abortCtrl) abortCtrl.abort()
})
</script>

<template>
  <template v-if="isLoggedIn">
    <Transition name="chat-panel">
      <div v-if="open" class="ai-chat-panel">
        <div class="ai-chat-header" :style="{ background: THEME_PRIMARY }">
          <span class="ai-chat-header__title">AI 助手</span>
          <div class="ai-chat-header__actions">
            <button class="ai-chat-header__btn" title="清空对话" @click="clearHistory">
              <NIcon :size="16"><TrashOutline /></NIcon>
            </button>
            <button class="ai-chat-header__btn" title="关闭" @click="open = false">
              <NIcon :size="18"><CloseOutline /></NIcon>
            </button>
          </div>
        </div>

        <div ref="listEl" class="ai-chat-body">
          <div v-if="!displayMessages.length" class="ai-chat-empty">
            有什么可以帮助你的？
          </div>
          <div
            v-for="(msg, idx) in displayMessages"
            :key="idx"
            class="ai-chat-msg"
            :class="msg.role === 'user' ? 'ai-chat-msg--user' : 'ai-chat-msg--ai'"
          >
            <div
              v-if="msg.role === 'assistant'"
              class="ai-chat-bubble ai-chat-bubble--ai"
              v-html="renderMd(msg.content)"
            />
            <div v-else class="ai-chat-bubble ai-chat-bubble--user">
              {{ msg.content }}
            </div>
          </div>
          <div v-if="loading && !streamingContent" class="ai-chat-typing">
            <NSpin :size="16" />
            <span>思考中...</span>
          </div>
        </div>

        <div class="ai-chat-footer">
          <NInput
            v-model:value="input"
            type="textarea"
            placeholder="输入消息..."
            :autosize="{ minRows: 1, maxRows: 4 }"
            :disabled="loading"
            @keydown="handleKeydown"
          />
          <NButton
            type="primary"
            circle
            :disabled="!input.trim() || loading"
            class="ai-chat-send"
            @click="send"
          >
            <template #icon>
              <NIcon><SendOutline /></NIcon>
            </template>
          </NButton>
        </div>
      </div>
    </Transition>

    <button
      class="ai-chat-fab"
      :style="{ background: THEME_PRIMARY }"
      title="AI 助手"
      @click="open = !open"
    >
      <NIcon :size="26" color="#fff">
        <ChatbubbleEllipsesOutline />
      </NIcon>
    </button>
  </template>
</template>

<style scoped>
.ai-chat-fab {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 9999;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.18);
  transition: transform 0.2s, box-shadow 0.2s;
}
.ai-chat-fab:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.24);
}

.ai-chat-panel {
  position: fixed;
  right: 24px;
  bottom: 88px;
  z-index: 9998;
  width: 380px;
  height: 520px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.16);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

@media (max-width: 480px) {
  .ai-chat-panel {
    right: 8px;
    left: 8px;
    bottom: 80px;
    width: auto;
    height: 70vh;
  }
}

.ai-chat-header {
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 14px;
  color: #fff;
}

.ai-chat-header__title {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.ai-chat-header__actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.ai-chat-header__btn {
  background: none;
  border: none;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.8);
  padding: 4px;
  display: flex;
  align-items: center;
  border-radius: 6px;
  transition: background 0.15s;
}
.ai-chat-header__btn:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.ai-chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #adb5bd;
  font-size: 14px;
}

.ai-chat-msg {
  display: flex;
}
.ai-chat-msg--user {
  justify-content: flex-end;
}
.ai-chat-msg--ai {
  justify-content: flex-start;
}

.ai-chat-bubble {
  max-width: 85%;
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.ai-chat-bubble--user {
  background: v-bind(THEME_PRIMARY);
  color: #fff;
  border-bottom-right-radius: 4px;
  white-space: pre-wrap;
}

.ai-chat-bubble--ai {
  background: #f1f3f5;
  color: #212529;
  border-bottom-left-radius: 4px;
}

.ai-chat-bubble--ai :deep(p) {
  margin: 0 0 8px;
}
.ai-chat-bubble--ai :deep(p:last-child) {
  margin-bottom: 0;
}
.ai-chat-bubble--ai :deep(pre) {
  background: #282c34;
  color: #abb2bf;
  border-radius: 8px;
  padding: 10px 12px;
  overflow-x: auto;
  font-size: 13px;
  margin: 6px 0;
}
.ai-chat-bubble--ai :deep(code) {
  font-family: 'Cascadia Code', 'Fira Code', Consolas, monospace;
  font-size: 13px;
}
.ai-chat-bubble--ai :deep(ul),
.ai-chat-bubble--ai :deep(ol) {
  padding-left: 18px;
  margin: 4px 0;
}

.ai-chat-typing {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #868e96;
  font-size: 13px;
  padding: 4px 0;
}

.ai-chat-footer {
  flex-shrink: 0;
  padding: 10px 12px;
  border-top: 1px solid #e9ecef;
  display: flex;
  align-items: flex-end;
  gap: 8px;
  background: #fff;
}

.ai-chat-footer :deep(.n-input) {
  flex: 1;
}

.ai-chat-send {
  flex-shrink: 0;
}

/* transition */
.chat-panel-enter-active,
.chat-panel-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.chat-panel-enter-from,
.chat-panel-leave-to {
  opacity: 0;
  transform: translateY(16px) scale(0.95);
}
</style>
