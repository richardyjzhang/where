import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
})

request.interceptors.request.use((config) => {
  const t = localStorage.getItem('where_satoken')
  if (t) {
    config.headers.set('satoken', t)
  }
  return config
})

request.interceptors.response.use(
  (res) => res,
  (err) => Promise.reject(err),
)

export default request
