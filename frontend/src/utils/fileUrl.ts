/**
 * 与 axios {@code request.ts} 一致：开发环境下使用 {@code BASE_URL + 'api'}（如 /where/api），
 * 以便 Vite 代理到后端；若配置了 {@code VITE_API_BASE_URL} 则优先使用。
 */
function resolvePublicApiUrl(path: string): string {
  const p = path.startsWith('/') ? path : `/${path}`
  const envBase = import.meta.env.VITE_API_BASE_URL
  if (envBase != null && String(envBase).trim() !== '') {
    return `${String(envBase).replace(/\/$/, '')}${p}`
  }
  const base = import.meta.env.BASE_URL || '/'
  return `${base}api${p}`.replace(/\/{2,}/g, '/')
}

/**
 * 将数据库中的封面信息转为浏览器可请求的 URL。
 * 本地托管封面统一走公开 {@code GET .../products/{id}/cover}，不在 URL 中暴露存储文件名；
 * 外链仍以 http(s) 原样返回。
 */
export function coverImageSrc(
  productId: number | null | undefined,
  stored: string | null | undefined,
): string {
  if (stored == null || !String(stored).trim()) return ''
  const s = String(stored).trim()
  if (s.startsWith('http://') || s.startsWith('https://')) return s
  if (productId != null && Number.isFinite(Number(productId))) {
    return resolvePublicApiUrl(`/products/${productId}/cover`)
  }
  return ''
}
