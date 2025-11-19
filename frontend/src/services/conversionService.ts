import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface Conversion {
  id: string
  sourceFileId: string
  bankId: string
  status: string
  mappingVersion: number | null
  errorMessage: string | null
  createdAt: string
}

export interface ConversionDetail {
  id: string
  sourceFileId: string
  sourceStoragePath: string
  transformedStoragePath: string | null
  bankId: string
  mappingVersion: number | null
  status: string
  errorMessage: string | null
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export const conversionService = {
  async listConversions(
    page: number = 0,
    size: number = 20,
    bankId?: string,
    status?: string
  ): Promise<PageResponse<Conversion>> {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString()
    })
    if (bankId) params.append('bankId', bankId)
    if (status) params.append('status', status)
    
    const response = await api.get(`/transform/conversions?${params.toString()}`)
    return response.data
  },

  async getConversion(id: string): Promise<ConversionDetail> {
    const response = await api.get(`/transform/conversions/${id}`)
    return response.data
  }
}

