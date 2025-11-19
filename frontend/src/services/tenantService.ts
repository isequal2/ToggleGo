import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface Tenant {
  id: string
  tenantId: string
  name: string
  domain?: string
  contactEmail: string
  contactPhone?: string
  status: 'PENDING_APPROVAL' | 'ACTIVE' | 'SUSPENDED' | 'INACTIVE'
  subscriptionPlan: string
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export const tenantService = {
  async listTenants(page: number = 0, size: number = 20, status?: string): Promise<PageResponse<Tenant>> {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString()
    })
    if (status) params.append('status', status)
    
    const response = await api.get(`/tenants?${params.toString()}`)
    return response.data
  },

  async getPendingApproval(): Promise<Tenant[]> {
    const response = await api.get('/tenants/pending-approval')
    return response.data
  },

  async getTenant(id: string): Promise<Tenant> {
    const response = await api.get(`/tenants/${id}`)
    return response.data
  },

  async approveTenant(id: string): Promise<void> {
    await api.put(`/tenants/${id}/approve`)
  },

  async suspendTenant(id: string): Promise<void> {
    await api.put(`/tenants/${id}/suspend`)
  },

  async rejectTenant(id: string): Promise<void> {
    await api.put(`/tenants/${id}/reject`)
  },

  async getCurrentTenant(): Promise<Tenant> {
    const response = await api.get('/tenants/current')
    return response.data
  }
}

