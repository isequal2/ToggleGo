import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'X-Tenant-ID': 'default-tenant' // Default tenant for development
  }
})

export interface FileInfo {
  fileId: string
  fileName: string
  storagePath: string
  status: string
  fileSize: number
}

export const ingestService = {
  async uploadFile(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    const response = await api.post('/ingest/files', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'X-Tenant-ID': 'default-tenant'
      }
    })
    return response.data
  },
  
  async listFiles(): Promise<FileInfo[]> {
    const response = await api.get('/ingest/files')
    return response.data
  }
}

