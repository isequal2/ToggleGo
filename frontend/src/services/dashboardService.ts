import api from './api'

export interface DashboardStats {
  totalFiles: number
  filesProcessed: number
  successRate: number
  totalMappings: number
  activeBanks: number
  recentActivity: ActivityItem[]
}

export interface ActivityItem {
  id: string
  type: 'FILE_UPLOAD' | 'TRANSFORMATION' | 'DISPATCH' | 'MAPPING_CREATED'
  description: string
  timestamp: string
}

export const dashboardService = {
  async getStats(): Promise<DashboardStats> {
    const response = await api.get('/dashboard/stats')
    return response.data
  }
}

