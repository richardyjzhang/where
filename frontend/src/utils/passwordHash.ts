import { sha256 } from 'js-sha256'

/** SHA-256 UTF-8 字符串，小写十六进制（与后端一致） */
export function sha256HexUtf8(text: string): string {
  return sha256(text)
}

/** 登录口令哈希：SHA-256(username + 明文密码) */
export function loginPasswordHash(username: string, plainPassword: string): string {
  return sha256(username + plainPassword)
}
