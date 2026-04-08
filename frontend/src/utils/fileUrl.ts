/**
 * 将数据库中的封面信息转为浏览器可请求的 URL。
 * 本地托管封面统一走 {@code GET /api/products/{id}/cover}，不在 URL 中暴露存储文件名；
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
    return `/api/products/${productId}/cover`
  }
  return ''
}
