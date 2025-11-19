import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { billingService } from '../../services/billingService'
import FileChargeBreakdown from '../../components/billing/FileChargeBreakdown'

export default function UsagePage() {
  const [selectedMonth, setSelectedMonth] = useState<number>(new Date().getMonth() + 1)
  const [selectedYear, setSelectedYear] = useState<number>(new Date().getFullYear())

  const { data: usageStats, isLoading } = useQuery({
    queryKey: ['usageStats', selectedMonth, selectedYear],
    queryFn: () => billingService.getUsageStats(selectedMonth, selectedYear)
  })

  const { data: charges } = useQuery({
    queryKey: ['fileCharges', selectedMonth, selectedYear],
    queryFn: () => billingService.getCharges(selectedMonth, selectedYear)
  })

  if (isLoading) {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
        </div>
      </div>
    )
  }

  const stats = usageStats || {
    filesProcessed: 0,
    includedFiles: 0,
    filesOverLimit: 0,
    totalCharges: 0,
    monthlyFee: 0,
    pricePerFile: 0,
    plan: 'FREE'
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <h2 className="text-2xl font-bold mb-6">Usage & Billing</h2>

      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Month
            </label>
            <select
              value={selectedMonth}
              onChange={(e) => setSelectedMonth(Number(e.target.value))}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            >
              {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                <option key={m} value={m}>
                  {new Date(2000, m - 1).toLocaleString('default', { month: 'long' })}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Year
            </label>
            <input
              type="number"
              value={selectedYear}
              onChange={(e) => setSelectedYear(Number(e.target.value))}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            />
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
        <div className="bg-white p-6 rounded-lg shadow">
          <h3 className="text-lg font-semibold mb-2 text-gray-600">Files Processed</h3>
          <p className="text-3xl font-bold text-blue-600">{stats.filesProcessed}</p>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <h3 className="text-lg font-semibold mb-2 text-gray-600">Included Files</h3>
          <p className="text-3xl font-bold text-green-600">{stats.includedFiles}</p>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <h3 className="text-lg font-semibold mb-2 text-gray-600">Over Limit</h3>
          <p className="text-3xl font-bold text-yellow-600">{stats.filesOverLimit}</p>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <h3 className="text-lg font-semibold mb-2 text-gray-600">Total Charges</h3>
          <p className="text-3xl font-bold text-purple-600">${stats.totalCharges.toFixed(2)}</p>
        </div>
      </div>

      <div className="bg-white p-6 rounded-lg shadow mb-6">
        <h3 className="text-lg font-semibold mb-4">Plan Details</h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div>
            <p className="text-sm text-gray-600">Current Plan</p>
            <p className="text-lg font-semibold">{stats.plan}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600">Monthly Fee</p>
            <p className="text-lg font-semibold">${stats.monthlyFee.toFixed(2)}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600">Price Per File</p>
            <p className="text-lg font-semibold">${stats.pricePerFile.toFixed(4)}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600">Remaining</p>
            <p className="text-lg font-semibold">
              {Math.max(0, stats.includedFiles - stats.filesProcessed)}
            </p>
          </div>
        </div>
      </div>

      <FileChargeBreakdown charges={charges || []} />
    </div>
  )
}

