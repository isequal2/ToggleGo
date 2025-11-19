import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface User {
  id: string
  email: string
  firstName?: string
  lastName?: string
  isActive: boolean
  roles: string[]
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export const userService = {
  async listUsers(page: number = 0, size: number = 20, email?: string): Promise<PageResponse<User>> {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString()
    })
    if (email) params.append('email', email)
    
    const response = await api.get(`/users?${params.toString()}`)
    return response.data
  },

  async getUser(id: string): Promise<User> {
    const response = await api.get(`/users/${id}`)
    return response.data
  },

  async createUser(userData: {
    email: string
    firstName: string
    lastName: string
    password: string
    roles: string[]
  }): Promise<User> {
    const response = await api.post('/users', userData)
    return response.data
  },

  async updateUser(id: string, userData: {
    firstName?: string
    lastName?: string
    isActive?: boolean
  }): Promise<User> {
    const response = await api.put(`/users/${id}`, userData)
    return response.data
  },

  async assignRoles(id: string, roles: string[]): Promise<void> {
    await api.put(`/users/${id}/roles`, { roles })
  },

  async resetPassword(id: string, newPassword: string): Promise<void> {
    await api.post(`/users/${id}/reset-password`, { newPassword })
  }
}

