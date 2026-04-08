import request from './request'

export interface UserItem {
  id: number
  username: string
  nickname: string | null
  admin: boolean
  createdAt: string | null
}

export interface UserSaveBody {
  username: string
  nickname?: string | null
  admin: boolean
}

export async function listUsersApi() {
  const { data } = await request.get<UserItem[]>('/admin/users')
  return data
}

export async function createUserApi(body: UserSaveBody) {
  const { data } = await request.post<UserItem>('/admin/users', body)
  return data
}

export async function updateUserApi(id: number, body: UserSaveBody) {
  const { data } = await request.put<UserItem>(`/admin/users/${id}`, body)
  return data
}

export async function deleteUserApi(id: number) {
  await request.delete(`/admin/users/${id}`)
}
