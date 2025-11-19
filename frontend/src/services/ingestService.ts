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
  createdAt: string
}

export interface FileDetail {
  fileId: string
  fileName: string
  storagePath: string
  status: string
  fileSize: number
  contentType: string
  fileHash: string
  createdAt: string
  updatedAt: string | null
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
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
  
  async listFiles(page: number = 0, size: number = 20, status?: string, fileName?: string): Promise<PageResponse<FileInfo>> {
    const params = new URLSearchParams({
      page: page.toString(),
      size: size.toString()
    })
    if (status) params.append('status', status)
    if (fileName) params.append('fileName', fileName)
    
    const response = await api.get(`/ingest/files?${params.toString()}`)
    return response.data
  },

  async getFile(fileId: string): Promise<FileDetail> {
    const response = await api.get(`/ingest/files/${fileId}`)
    return response.data
  },

  async deleteFile(fileId: string): Promise<void> {
    await api.delete(`/ingest/files/${fileId}`)
  },

  async downloadFile(fileId: string): Promise<void> {
    const response = await api.get(`/ingest/files/${fileId}/download`, {
      responseType: 'blob'
    })
    const blob = new Blob([response.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `file-${fileId}`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }
}

