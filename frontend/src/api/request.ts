import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
})

request.interceptors.request.use((config) => {
  // TODO: 附加 token
  return config
})

request.interceptors.response.use(
  (res) => res,
  (err) => Promise.reject(err),
)

export default request
