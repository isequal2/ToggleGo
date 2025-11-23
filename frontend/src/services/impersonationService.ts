import axios from 'axios'
import { User, Tenant } from './authService'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface ImpersonationContext {
  impersonatedUser: User
  impersonatedTenant: Tenant
  originalUser: User
  originalTenantId: string
}

export const impersonationService = {
  async impersonateUser(userId: string, tenantId?: string): Promise<ImpersonationContext> {
    const response = await api.post('/auth/impersonate', { userId, tenantId })
    return response.data
  },

  stopImpersonation() {
    // Clear impersonation from localStorage
    localStorage.removeItem('impersonation_context')
    localStorage.removeItem('impersonated_user')
    localStorage.removeItem('impersonated_tenant')
    localStorage.removeItem('original_user')
    localStorage.removeItem('original_tenant')
  },

  getImpersonationContext(): ImpersonationContext | null {
    const context = localStorage.getItem('impersonation_context')
    if (!context) return null
    try {
      return JSON.parse(context)
    } catch {
      return null
    }
  },

  setImpersonationContext(context: ImpersonationContext) {
    localStorage.setItem('impersonation_context', JSON.stringify(context))
  }
}

