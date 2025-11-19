import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'X-Tenant-ID': 'default-tenant'
  }
})

export interface UsageStats {
  filesProcessed: number
  includedFiles: number
  filesOverLimit: number
  totalCharges: number
  monthlyFee: number
  pricePerFile: number
  plan: string
  month: number
  year: number
}

export interface FileCharge {
  id: string
  fileId: string
  chargeAmount: number
  chargeMonth: number
  chargeYear: number
  planName: string | null
}

export const billingService = {
  async getUsageStats(month?: number, year?: number): Promise<UsageStats> {
    const params = new URLSearchParams()
    if (month) params.append('month', month.toString())
    if (year) params.append('year', year.toString())
    
    const response = await api.get(`/billing/usage?${params.toString()}`)
    return response.data
  },

  async getCharges(month?: number, year?: number): Promise<FileCharge[]> {
    const params = new URLSearchParams()
    if (month) params.append('month', month.toString())
    if (year) params.append('year', year.toString())
    
    const response = await api.get(`/billing/charges?${params.toString()}`)
    return response.data
  }
}

