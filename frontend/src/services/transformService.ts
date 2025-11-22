import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant' // Default tenant for development
  }
})

export interface BankMapping {
  id: string
  bankId: string
  version: number
}

export const transformService = {
  async transformFile(fileId: string, bankId: string, mappingVersion?: number) {
    const response = await api.post(`/transform/files/${fileId}`, {
      bankId,
      mappingVersion
    })
    return response.data
  },

  async getBankMappings(): Promise<BankMapping[]> {
    const response = await api.get('/transform/bank-mappings')
    return response.data
  },

  async getTransformedFile(fileId: string): Promise<string> {
    const response = await api.get(`/transform/files/${fileId}/transformed`, {
      responseType: 'text'
    })
    return response.data
  },

  async simulate(fileId: string, storagePath: string, bankId: string) {
    const response = await api.post('/transform/simulate', null, {
      params: { fileId, storagePath, bankId }
    })
    return response.data
  }
}

