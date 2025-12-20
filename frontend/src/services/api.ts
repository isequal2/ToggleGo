import axios from 'axios'

// Create a base axios instance with common configuration
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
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

    // Get tenant ID from impersonation context if active, otherwise from dev_tenant
    let tenantId = 'default-tenant'

    // Check for impersonation first
    const impersonationData = localStorage.getItem('impersonation_context')
    if (impersonationData) {
      try {
        const impersonation = JSON.parse(impersonationData)
        if (impersonation.impersonatedTenant && impersonation.impersonatedTenant.tenantId) {
          tenantId = impersonation.impersonatedTenant.tenantId
        }
      } catch (e) {
        console.error('Error parsing impersonation context', e)
      }
    } else {
      // Otherwise get from logged-in user's tenant info
      const tenantData = localStorage.getItem('dev_tenant')
      if (tenantData) {
        try {
          const tenant = JSON.parse(tenantData)
          tenantId = tenant.tenantId || 'default-tenant'
        } catch (e) {
          console.error('Error parsing tenant data', e)
        }
      }
    }

    config.headers['X-Tenant-ID'] = tenantId

    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default api

