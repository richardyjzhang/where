import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || `${import.meta.env.BASE_URL}api`,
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
  (err) => {
    if (err.response?.status === 401) {
      const isLoginRequest = err.config?.url?.includes('/auth/login')
      if (!isLoginRequest) {
        localStorage.removeItem('where_satoken')
        localStorage.removeItem('where_username')
        localStorage.removeItem('where_nickname')
        const hash = window.location.hash || ''
        if (!hash.startsWith('#/login')) {
          const currentRoute = hash.replace(/^#/, '') || '/'
          window.location.hash = `/login?redirect=${encodeURIComponent(currentRoute)}`
          window.location.reload()
        }
      }
    }
    return Promise.reject(err)
  },
)

export default request
