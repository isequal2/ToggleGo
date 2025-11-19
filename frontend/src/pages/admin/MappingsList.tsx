import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { mappingService } from '../../services/mappingService'
import MappingTable from '../../components/mappings/MappingTable'
import MappingVersionHistory from '../../components/mappings/MappingVersionHistory'
import Pagination from '../../components/common/Pagination'

export default function MappingsList() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [bankIdFilter, setBankIdFilter] = useState<string>('')
  const [isActiveFilter, setIsActiveFilter] = useState<boolean | null>(null)
  const [selectedBankId, setSelectedBankId] = useState<string | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['mappings', page, size, bankIdFilter, isActiveFilter],
    queryFn: () => mappingService.listMappings(page, size, bankIdFilter || undefined, isActiveFilter !== null ? isActiveFilter : undefined)
  })

  const activateMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.activateMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  const deactivateMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.deactivateMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  const deleteMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.deleteMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold">Bank Mappings</h2>
        <a
          href="/admin/mappings/create"
          className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700"
        >
          Create Mapping
        </a>
      </div>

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
              value={isActiveFilter === null ? '' : isActiveFilter.toString()}
              onChange={(e) => {
                const value = e.target.value
                setIsActiveFilter(value === '' ? null : value === 'true')
                setPage(0)
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            >
              <option value="">All</option>
              <option value="true">Active</option>
              <option value="false">Inactive</option>
            </select>
          </div>
          <div className="flex items-end">
            <button
              onClick={() => {
                setBankIdFilter('')
                setIsActiveFilter(null)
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
          <MappingTable
            mappings={data.content}
            onViewVersions={(bankId) => setSelectedBankId(bankId)}
            onActivate={(bankId, version) => activateMutation.mutate({ bankId, version })}
            onDeactivate={(bankId, version) => deactivateMutation.mutate({ bankId, version })}
            onDelete={(bankId, version) => {
              if (confirm('Are you sure you want to delete this mapping version?')) {
                deleteMutation.mutate({ bankId, version })
              }
            }}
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

      {selectedBankId && (
        <MappingVersionHistory
          bankId={selectedBankId}
          onClose={() => setSelectedBankId(null)}
        />
      )}
    </div>
  )
}

