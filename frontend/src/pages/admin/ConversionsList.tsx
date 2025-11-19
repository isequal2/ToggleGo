import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { conversionService } from '../../services/conversionService'
import ConversionTable from '../../components/conversions/ConversionTable'
import ConversionDetailModal from '../../components/conversions/ConversionDetailModal'
import Pagination from '../../components/common/Pagination'

export default function ConversionsList() {
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [bankIdFilter, setBankIdFilter] = useState<string>('')
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [selectedConversion, setSelectedConversion] = useState<string | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['conversions', page, size, bankIdFilter, statusFilter],
    queryFn: () => conversionService.listConversions(page, size, bankIdFilter || undefined, statusFilter || undefined)
  })

  return (
    <div className="px-4 py-6 sm:px-0">
      <h2 className="text-2xl font-bold mb-6">Transformations</h2>

      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Bank ID
            </label>
            <input
              type="text"
              value={bankIdFilter}
              onChange={(e) => {
                setBankIdFilter(e.target.value)
                setPage(0)
              }}
              placeholder="Filter by bank ID..."
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Status
            </label>
            <select
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value)
                setPage(0)
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            >
              <option value="">All</option>
              <option value="COMPLETED">Completed</option>
              <option value="FAILED">Failed</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="PENDING">Pending</option>
            </select>
          </div>
          <div className="flex items-end">
            <button
              onClick={() => {
                setBankIdFilter('')
                setStatusFilter('')
                setPage(0)
              }}
              className="w-full px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
            >
              Reset Filters
            </button>
          </div>
        </div>
      </div>

      {isLoading && (
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
        </div>
      )}

      {data && (
        <>
          <ConversionTable
            conversions={data.content}
            onViewDetails={(id) => setSelectedConversion(id)}
          />
          
          <Pagination
            currentPage={page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            pageSize={size}
            onPageChange={setPage}
          />
        </>
      )}

      {selectedConversion && (
        <ConversionDetailModal
          conversionId={selectedConversion}
          onClose={() => setSelectedConversion(null)}
        />
      )}
    </div>
  )
}

