import request from './request'

/** 与 axios request 一致的 API 根路径（含 /api） */
export function siteConfigApiBase(): string {
  return import.meta.env.VITE_API_BASE_URL || `${import.meta.env.BASE_URL}api`
}

/** 公开：登录页背景图（可直接作 img src，未配置时可能 404） */
export function loginBgImageUrl(cacheBust?: number): string {
  const q = cacheBust != null ? `?t=${cacheBust}` : ''
  return `${siteConfigApiBase()}/site-config/login-bg${q}`
}

/** 公开：登录页 icon */
export function loginIconImageUrl(cacheBust?: number): string {
  const q = cacheBust != null ? `?t=${cacheBust}` : ''
  return `${siteConfigApiBase()}/site-config/login-icon${q}`
}

/** 需登录：公司 icon URL（浏览器 img 无法带头，请用 fetchCompanyIconBlobUrl） */
export function companyIconImageUrl(cacheBust?: number): string {
  const q = cacheBust != null ? `?t=${cacheBust}` : ''
  return `${siteConfigApiBase()}/site-config/company-icon${q}`
}

export async function fetchCompanyIconBlobUrl(cacheBust?: number): Promise<string | null> {
  try {
    const { data } = await request.get<Blob>('/site-config/company-icon', {
      responseType: 'blob',
      params: cacheBust != null ? { t: cacheBust } : undefined,
    })
    if (!data || data.size === 0) return null
    return URL.createObjectURL(data)
  } catch {
    return null
  }
}

export async function getSystemNameApi(): Promise<string> {
  const { data } = await request.get<{ name?: string }>('/site-config/system-name')
  return data?.name?.trim() ?? ''
}

export async function uploadLoginBgApi(file: File) {
  const fd = new FormData()
  fd.append('file', file)
  const { data } = await request.post('/admin/site-config/login-bg', fd)
  return data
}

export async function uploadLoginIconApi(file: File) {
  const fd = new FormData()
  fd.append('file', file)
  const { data } = await request.post('/admin/site-config/login-icon', fd)
  return data
}

export async function uploadCompanyIconApi(file: File) {
  const fd = new FormData()
  fd.append('file', file)
  const { data } = await request.post('/admin/site-config/company-icon', fd)
  return data
}

export async function updateSystemNameApi(name: string | null) {
  const { data } = await request.post('/admin/site-config/system-name', { name })
  return data
}

export async function getAiConfigApi(): Promise<{ apiKey: string; model: string }> {
  const { data } = await request.get<{ apiKey: string; model: string }>('/admin/site-config/ai')
  return data
}

export async function updateAiConfigApi(apiKey: string | null, model: string) {
  const { data } = await request.post('/admin/site-config/ai', { apiKey, model })
  return data
}
