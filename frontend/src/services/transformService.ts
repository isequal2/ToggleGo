import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

export const transformService = {
  async simulate(fileId: string, storagePath: string, bankId: string) {
    const response = await api.post('/transform/simulate', null, {
      params: { fileId, storagePath, bankId }
    })
    return response.data
  }
}

