import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface Mapping {
  id: string
  bankId: string
  version: number
  isActive: boolean
  createdAt: string
}

export interface MappingDetail {
  id: string
  bankId: string
  version: number
  mappingDefinition: string
  isActive: boolean
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export const mappingService = {
  async createMapping(bankId: string, mappingDefinition: string) {
    const response = await api.post('/mappings', { bankId, mappingDefinition })
    return response.data
  },
  
  async listMappings(page: number = 0, size: number = 20, bankId?: string, isActive?: boolean): Promise<PageResponse<Mapping>> {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString()
    })
    if (bankId) params.append('bankId', bankId)
    if (isActive !== undefined) params.append('isActive', isActive.toString())
    
    const response = await api.get(`/mappings?${params.toString()}`)
    return response.data
  },
  
  async getMappings(bankId: string): Promise<Mapping[]> {
    const response = await api.get(`/mappings/${bankId}`)
    return response.data
  },
  
  async getMappingVersion(bankId: string, version: number): Promise<MappingDetail> {
    const response = await api.get(`/mappings/${bankId}/versions/${version}`)
    return response.data
  },

  async activateMapping(bankId: string, version: number): Promise<void> {
    await api.put(`/mappings/${bankId}/versions/${version}/activate`)
  },

  async deactivateMapping(bankId: string, version: number): Promise<void> {
    await api.put(`/mappings/${bankId}/versions/${version}/deactivate`)
  },

  async deleteMapping(bankId: string, version: number): Promise<void> {
    await api.delete(`/mappings/${bankId}/versions/${version}`)
  },

  async updateMapping(bankId: string, mappingDefinition: string): Promise<MappingDetail> {
    const response = await api.put(`/mappings/${bankId}/update`, { mappingDefinition })
    return response.data
  }
}

