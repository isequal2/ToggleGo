import axios from 'axios'

// Create a base axios instance with common configuration
const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

// Add interceptor to include Authorization and X-Tenant-ID headers from localStorage
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('access_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // Get tenant ID from logged-in user's tenant info
    const tenantData = localStorage.getItem('dev_tenant')
    if (tenantData) {
      try {
        const tenant = JSON.parse(tenantData)
        config.headers['X-Tenant-ID'] = tenant.tenantId || 'default-tenant'
      } catch (e) {
        config.headers['X-Tenant-ID'] = 'default-tenant'
      }
    } else {
      config.headers['X-Tenant-ID'] = 'default-tenant'
    }

    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default api

