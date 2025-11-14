import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

export const mappingService = {
  async createMapping(bankId: string, mappingDefinition: string) {
    const response = await api.post('/mappings', { bankId, mappingDefinition })
    return response.data
  },
  
  async getMappings(bankId: string) {
    const response = await api.get(`/mappings/${bankId}`)
    return response.data
  },
  
  async getMappingVersion(bankId: string, version: number) {
    const response = await api.get(`/mappings/${bankId}/versions/${version}`)
    return response.data
  }
}

