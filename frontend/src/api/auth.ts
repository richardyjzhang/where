import request from './request'

export interface LoginResponse {
  token: string
  username: string
  nickname: string
  admin: boolean
}

export async function loginApi(username: string, passwordHash: string) {
  const { data } = await request.post<LoginResponse>('/auth/login', {
    username,
    passwordHash,
  })
  return data
}

export async function logoutApi() {
  await request.post('/auth/logout')
}
