export interface ChatMessage {
  role: 'user' | 'assistant' | 'system'
  content: string
}

/**
 * 向后端 SSE 代理发送聊天请求，逐块回调 AI 回复内容。
 * 返回一个 AbortController，调用方可在需要时中止请求。
 */
export function streamChat(
  messages: ChatMessage[],
  onChunk: (text: string) => void,
  onDone: () => void,
  onError: (err: string) => void,
): AbortController {
  const controller = new AbortController()

  const baseURL =
    import.meta.env.VITE_API_BASE_URL || `${import.meta.env.BASE_URL}api`
  const url = `${baseURL}/chat/completions`
  const token = localStorage.getItem('where_satoken')

  fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { satoken: token } : {}),
    },
    body: JSON.stringify({ messages }),
    signal: controller.signal,
  })
    .then(async (resp) => {
      if (!resp.ok) {
        const text = await resp.text().catch(() => '')
        onError(text || `HTTP ${resp.status}`)
        return
      }
      const reader = resp.body?.getReader()
      if (!reader) {
        onError('无法读取响应流')
        return
      }
      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split('\n')
        buffer = lines.pop() ?? ''

        for (const line of lines) {
          const trimmed = line.trim()
          if (!trimmed || trimmed.startsWith(':')) continue
          if (trimmed.startsWith('data:')) {
            const jsonStr = trimmed.slice(5).trim()
            if (jsonStr === '[DONE]') continue
            try {
              const parsed = JSON.parse(jsonStr)
              const delta = parsed.choices?.[0]?.delta?.content
              if (delta) onChunk(delta)
            } catch {
              // non-JSON data line, skip
            }
          }
        }
      }
      onDone()
    })
    .catch((err) => {
      if (err.name !== 'AbortError') {
        onError(err.message || '请求失败')
      }
    })

  return controller
}
