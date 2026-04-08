/** 与后端 FileService 上传白名单一致：png / jpg / jpeg，不区分大小写 */

const ALLOWED_EXT = new Set(['png', 'jpg', 'jpeg'])

export function isAllowedCoverUploadFile(file: File): boolean {
  const name = file.name
  const dot = name.lastIndexOf('.')
  if (dot < 0 || dot === name.length - 1) return false
  return ALLOWED_EXT.has(name.slice(dot + 1).toLowerCase())
}

/** NUpload accept：扩展名 + MIME，减少误选（仍以代码校验为准） */
export const COVER_UPLOAD_ACCEPT = '.png,.jpg,.jpeg,.PNG,.JPG,.JPEG,image/png,image/jpeg'
